package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import org.vaadin.example.dados.*;

public class CandidatoPanel extends VerticalLayout implements Atualizavel {

    private final AppACMEPolling app;
    private final Grid<Candidato> grid = new Grid<>(Candidato.class, false);
    private final ComboBox<Partido> comboPartido = new ComboBox<>("Partido");
    private final ComboBox<Localidade> comboLocalidade = new ComboBox<>("Localidade");

    public CandidatoPanel(AppACMEPolling app) {
        this.app = app;

        RadioButtonGroup<String> tipoCandidato = new RadioButtonGroup<>("Cargo");
        tipoCandidato.setItems("Presidente", "Governador");
        tipoCandidato.setValue("Presidente");

        IntegerField campoNumero = new IntegerField("Número");
        TextField campoNome = new TextField("Nome");
        NumberField campoPatrimonio = new NumberField("Patrimônio");
        TextField campoEscolaridade = new TextField("Escolaridade");
        campoEscolaridade.setVisible(false);

        tipoCandidato.addValueChangeListener(e -> {
            boolean isPresidente = "Presidente".equals(e.getValue());
            campoPatrimonio.setVisible(isPresidente);
            campoEscolaridade.setVisible(!isPresidente);
        });

        comboPartido.setItemLabelGenerator(p -> p.getCodigo() + " - " + p.getNome());
        comboLocalidade.setItemLabelGenerator(l -> l.getCep() + " - " + l.getNome());

        Button btnCadastrar = new Button("Cadastrar Candidato", e -> {
            try {
                if (campoNumero.isEmpty() || campoNome.isEmpty() || comboPartido.isEmpty() || comboLocalidade.isEmpty()) {
                    throw new IllegalArgumentException("Preencha número, nome, partido e localidade.");
                }
                Candidato novo;
                if ("Presidente".equals(tipoCandidato.getValue())) {
                    if (campoPatrimonio.isEmpty() || campoPatrimonio.getValue() < 0) {
                        throw new IllegalArgumentException("Informe um patrimônio válido.");
                    }
                    novo = new Presidente(campoNumero.getValue(), campoNome.getValue().trim(),
                            comboPartido.getValue(), comboLocalidade.getValue(), campoPatrimonio.getValue());
                } else {
                    if (campoEscolaridade.isEmpty()) {
                        throw new IllegalArgumentException("Informe a escolaridade.");
                    }
                    novo = new Governador(campoNumero.getValue(), campoNome.getValue().trim(),
                            comboPartido.getValue(), comboLocalidade.getValue(), campoEscolaridade.getValue().trim());
                }
                app.getCadastroCandidatos().cadastrar(novo);
                campoNumero.clear();
                campoNome.clear();
                campoPatrimonio.clear();
                campoEscolaridade.clear();
                atualizar();
                Notification.show("Candidato cadastrado!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show("Erro: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        
        ComboBox<SituacaoCandidato> comboSituacao = new ComboBox<>("Nova Situação");
        comboSituacao.setItems(SituacaoCandidato.values());

        Button btnAlterarSituacao = new Button("Alterar Situação", e -> {
            Candidato selecionado = grid.asSingleSelect().getValue();
            if (selecionado == null || comboSituacao.isEmpty()) {
                Notification.show("Selecione um candidato na tabela e a nova situação.")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            boolean alterado = selecionado.alterarSituacao(comboSituacao.getValue());
            if (alterado) {
                atualizar();
                Notification.show("Situação atualizada!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } else {
                Notification.show("Transição de estado não permitida a partir de " + selecionado.getSituacao())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        Button btnRemover = new Button("Remover Candidato", e -> {
            Candidato selecionado = grid.asSingleSelect().getValue();
            if (selecionado == null) {
                Notification.show("Selecione um candidato na tabela para remover.")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            ConfirmDialog dialog = new ConfirmDialog(
                    "Confirmar remoção",
                    "Deseja remover logicamente o candidato " + selecionado.getNome() + "?",
                    "Sim, remover", ev -> {
                        if (app.getCadastroCandidatos().removerLogicamente(selecionado.getNumero())) {
                            atualizar();
                            Notification.show("Candidato marcado como REMOVIDO.")
                                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        } else {
                            Notification.show("Não foi possível remover o candidato na situação atual.")
                                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        }
                    },
                    "Cancelar", ev -> {}
            );
            dialog.open();
        });
        btnRemover.addThemeVariants(ButtonVariant.LUMO_ERROR);

        grid.addColumn(Candidato::getNumero).setHeader("Número").setAutoWidth(true);
        grid.addColumn(Candidato::getNome).setHeader("Nome").setAutoWidth(true);
        grid.addColumn(c -> c instanceof Presidente ? "Presidente" : "Governador").setHeader("Cargo").setAutoWidth(true);
        grid.addColumn(Candidato::getSituacao).setHeader("Situação").setAutoWidth(true);
        grid.addColumn(c -> c.getPartido().getCodigo() + " - " + c.getPartido().getNome()).setHeader("Partido");
        grid.addColumn(c -> c.getLocalidade().getCep() + " - " + c.getLocalidade().getNome()).setHeader("Localidade");
        grid.addColumn(Candidato::getDescricao).setHeader("Descrição Completa");

        HorizontalLayout linha1 = new HorizontalLayout(tipoCandidato, campoNumero, campoNome, campoPatrimonio, campoEscolaridade);
        linha1.setAlignItems(Alignment.END);
        HorizontalLayout linha2 = new HorizontalLayout(comboPartido, comboLocalidade, btnCadastrar);
        linha2.setAlignItems(Alignment.END);
        HorizontalLayout acoes = new HorizontalLayout(comboSituacao, btnAlterarSituacao, btnRemover);
        acoes.setAlignItems(Alignment.END);

        add(linha1, linha2, acoes, grid);
        atualizar();
    }

    @Override
    public void atualizar() {
        comboPartido.setItems(app.getCadastroPartidos().listarTodos());
        comboLocalidade.setItems(app.getCadastroLocalidades().listarTodos());
        var lista = app.getCadastroCandidatos().listarTodos();
        grid.setItems(lista);
        if (lista.isEmpty()) {
            Notification.show("Nenhum candidato cadastrado.").addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}