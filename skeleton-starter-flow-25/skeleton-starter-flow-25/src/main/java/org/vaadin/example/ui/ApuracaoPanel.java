package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.vaadin.example.dados.*;

import java.util.*;

public class ApuracaoPanel extends VerticalLayout {

    private final AppACMEPolling app;
    private final ComboBox<Localidade> comboLocalidade = new ComboBox<>("Selecione a Localidade");
    private final Paragraph resultadoEleito = new Paragraph();
    private final Paragraph resultadoPartido = new Paragraph();

    public ApuracaoPanel(AppACMEPolling app) {
        this.app = app;
        comboLocalidade.setItemLabelGenerator(l -> l.getCep() + " - " + l.getNome());

        Button btnEleito = new Button("Mostrar Eleito da Localidade", e -> mostrarEleito());
        Button btnPartido = new Button("Mostrar Partido com Mais Votos Válidos", e -> mostrarPartidoMaisVotado());

        HorizontalLayout linhaLocal = new HorizontalLayout(comboLocalidade, btnEleito);
        linhaLocal.setAlignItems(Alignment.END);

        add(new H3("Eleito por Localidade"), linhaLocal, resultadoEleito,
                new H3("Partido com Mais Votos Válidos"), btnPartido, resultadoPartido);
        atualizar();
    }

    private void mostrarEleito() {
        Localidade localidade = comboLocalidade.getValue();
        if (localidade == null) {
            Notification.show("Selecione uma localidade.").addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        Map<Candidato, Integer> contagem = new HashMap<>();
        Map<Candidato, Integer> ultimaHora = new HashMap<>();

        for (Voto v : app.getCadastroVotos().listarTodos()) {
            Candidato c = v.getCandidato();
            if (v.getLocalidade().getCep().equals(localidade.getCep())
                    && (c.getSituacao() == SituacaoCandidato.ELEGIVEL || c.getSituacao() == SituacaoCandidato.ELEITO)) {
                contagem.merge(c, 1, Integer::sum);
                ultimaHora.merge(c, v.getHora(), Math::max);
            }
        }

        if (contagem.isEmpty()) {
            resultadoEleito.setText("");
            Notification.show("Não há candidato eleito para esta localidade.")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        Candidato eleito = contagem.keySet().stream()
                .max(Comparator.<Candidato>comparingInt(contagem::get)
                        .thenComparing(Comparator.comparingInt(ultimaHora::get).reversed()))
                .orElse(null);

        if (eleito != null) {
            resultadoEleito.setText("Eleito: " + eleito.getDescricao()
                    + " | Votos válidos: " + contagem.get(eleito)
                    + " | Último voto às " + ultimaHora.get(eleito) + "h");
        }
    }

    private void mostrarPartidoMaisVotado() {
        var partidos = app.getCadastroPartidos().listarTodos();
        if (partidos.isEmpty()) {
            resultadoPartido.setText("");
            Notification.show("Não existem partidos cadastrados.").addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        Map<Partido, Integer> votosPorPartido = new HashMap<>();
        Map<Partido, Set<Candidato>> candidatosComVoto = new HashMap<>();

        for (Voto v : app.getCadastroVotos().listarTodos()) {
            Candidato c = v.getCandidato();
            if (c.getSituacao() == SituacaoCandidato.ELEGIVEL || c.getSituacao() == SituacaoCandidato.ELEITO) {
                Partido p = c.getPartido();
                votosPorPartido.merge(p, 1, Integer::sum);
                candidatosComVoto.computeIfAbsent(p, k -> new LinkedHashSet<>()).add(c);
            }
        }

        Partido vencedor = votosPorPartido.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (vencedor == null) {
            resultadoPartido.setText("Nenhum partido recebeu votos válidos até o momento.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Partido: ").append(vencedor.getCodigo()).append(" - ").append(vencedor.getNome())
                .append(" (").append(votosPorPartido.get(vencedor)).append(" votos válidos) | Candidatos: ");
        for (Candidato c : candidatosComVoto.getOrDefault(vencedor, Set.of())) {
            sb.append("[").append(c.getDescricao()).append("] ");
        }
        resultadoPartido.setText(sb.toString());
    }

    public void atualizar() {
        comboLocalidade.setItems(app.getCadastroLocalidades().listarTodos());
    }
}