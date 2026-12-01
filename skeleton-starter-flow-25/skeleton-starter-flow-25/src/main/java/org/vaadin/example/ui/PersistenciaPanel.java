package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.vaadin.example.dados.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PersistenciaPanel extends VerticalLayout {

    private final AppACMEPolling app;

    public PersistenciaPanel(AppACMEPolling app) {
        this.app = app;

        TextField campoNome = new TextField("Nome base do arquivo (sem extensão)");
        campoNome.setPlaceholder("Ex: SALVO");

        Button btnSalvar = new Button("Salvar Dados", e -> salvar(campoNome.getValue()));
        Button btnCarregar = new Button("Carregar Dados", e -> carregar(campoNome.getValue()));

        HorizontalLayout linha = new HorizontalLayout(campoNome, btnSalvar, btnCarregar);
        linha.setAlignItems(Alignment.END);
        add(linha);
    }

    private void salvar(String base) {
        if (base == null || base.isBlank()) {
            Notification.show("Digite um nome base para o arquivo.").addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        String prefixo = base.trim();
        try {
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of(prefixo + "_PARTIDOS.CSV"), StandardCharsets.UTF_8)) {
                bw.write("cod;nome\n");
                for (Partido p : app.getCadastroPartidos().listarTodos()) {
                    bw.write(p.getCodigo() + ";" + p.getNome() + "\n");
                }
            }
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of(prefixo + "_LOCALIDADES.CSV"), StandardCharsets.UTF_8)) {
                bw.write("cep;nome;qtd_eleitores;tipo_local\n");
                for (Localidade l : app.getCadastroLocalidades().listarTodos()) {
                    bw.write(l.getCep() + ";" + l.getNome() + ";" + l.getQtdEleitores() + ";" + l.getTipoLocalidade().name() + "\n");
                }
            }
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of(prefixo + "_CANDIDATOS.CSV"), StandardCharsets.UTF_8)) {
                bw.write("numero;nome;codigo;cep;tipo;patrimonio_escolaridade;situacao\n");
                for (Candidato c : app.getCadastroCandidatos().listarTodos()) {
                    int tipo = (c instanceof Presidente) ? 1 : 2;
                    String extra = (c instanceof Presidente)
                            ? String.valueOf(((Presidente) c).getPatrimonio())
                            : ((Governador) c).getEscolaridade();
                    bw.write(c.getNumero() + ";" + c.getNome() + ";" + c.getPartido().getCodigo() + ";"
                            + c.getLocalidade().getCep() + ";" + tipo + ";" + extra + ";" + c.getSituacao().name() + "\n");
                }
            }
            try (BufferedWriter bw = Files.newBufferedWriter(Path.of(prefixo + "_VOTOS.CSV"), StandardCharsets.UTF_8)) {
                bw.write("id;hora;numero;cep\n");
                for (Voto v : app.getCadastroVotos().listarTodos()) {
                    bw.write(v.getId() + ";" + v.getHora() + ";" + v.getCandidato().getNumero() + ";" + v.getLocalidade().getCep() + "\n");
                }
            }
            Notification.show("Dados salvos com prefixo '" + prefixo + "'!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception ex) {
            Notification.show("Erro ao salvar dados: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void carregar(String base) {
        if (base == null || base.isBlank()) {
            Notification.show("Digite o nome base dos arquivos salvos.").addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        String prefixo = base.trim();
        Path pPartidos = Path.of(prefixo + "_PARTIDOS.CSV");
        Path pLocalidades = Path.of(prefixo + "_LOCALIDADES.CSV");
        Path pCandidatos = Path.of(prefixo + "_CANDIDATOS.CSV");
        Path pVotos = Path.of(prefixo + "_VOTOS.CSV");

        if (!Files.exists(pPartidos) || !Files.exists(pLocalidades) || !Files.exists(pCandidatos) || !Files.exists(pVotos)) {
            Notification.show("Arquivos com prefixo '" + prefixo + "' não encontrados.")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            app.getCadastroVotos().limpar();
            app.getCadastroCandidatos().limpar();
            app.getCadastroLocalidades().limpar();
            app.getCadastroPartidos().limpar();

            try (BufferedReader br = Files.newBufferedReader(pPartidos, StandardCharsets.UTF_8)) {
                br.readLine();
                String linha;
                while ((linha = br.readLine()) != null) {
                    if (linha.isBlank()) continue;
                    String[] p = linha.split(";");
                    app.getCadastroPartidos().cadastrar(new Partido(Integer.parseInt(p[0].trim()), p[1].trim()));
                }
            }
            try (BufferedReader br = Files.newBufferedReader(pLocalidades, StandardCharsets.UTF_8)) {
                br.readLine();
                String linha;
                while ((linha = br.readLine()) != null) {
                    if (linha.isBlank()) continue;
                    String[] p = linha.split(";");
                    app.getCadastroLocalidades().cadastrar(new Localidade(
                            p[0].trim(), p[1].trim(), Long.parseLong(p[2].trim()),
                            TipoLocalidade.valueOf(p[3].trim().toUpperCase())
                    ));
                }
            }
            Map<Candidato, SituacaoCandidato> situacoes = new HashMap<>();
            try (BufferedReader br = Files.newBufferedReader(pCandidatos, StandardCharsets.UTF_8)) {
                br.readLine();
                String linha;
                while ((linha = br.readLine()) != null) {
                    if (linha.isBlank()) continue;
                    String[] p = linha.split(";");
                    Partido partido = app.getCadastroPartidos().buscarPorCodigo(Integer.parseInt(p[2].trim()));
                    Localidade loc = app.getCadastroLocalidades().buscarPorCep(p[3].trim());
                    int tipo = Integer.parseInt(p[4].trim());
                    Candidato c = (tipo == 1)
                            ? new Presidente(Integer.parseInt(p[0].trim()), p[1].trim(), partido, loc, Double.parseDouble(p[5].trim()))
                            : new Governador(Integer.parseInt(p[0].trim()), p[1].trim(), partido, loc, p[5].trim());

                    if (p.length >= 7) {
                        SituacaoCandidato sit = SituacaoCandidato.valueOf(p[6].trim().toUpperCase());
                        if (sit != SituacaoCandidato.PRE_CANDIDATO) {
                            c.alterarSituacao(SituacaoCandidato.ELEGIVEL);
                            situacoes.put(c, sit);
                        }
                    }
                    app.getCadastroCandidatos().cadastrar(c);
                }
            }
            try (BufferedReader br = Files.newBufferedReader(pVotos, StandardCharsets.UTF_8)) {
                br.readLine();
                String linha;
                while ((linha = br.readLine()) != null) {
                    if (linha.isBlank()) continue;
                    String[] p = linha.split(";");
                    Candidato c = app.getCadastroCandidatos().buscarPorNumero(Integer.parseInt(p[2].trim()));
                    Localidade l = app.getCadastroLocalidades().buscarPorCep(p[3].trim());
                    app.getCadastroVotos().cadastrar(new Voto(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), c, l));
                }
            }
            situacoes.forEach(Candidato::alterarSituacao);
            Notification.show("Dados carregados com sucesso!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception ex) {
            Notification.show("Erro ao carregar dados: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}