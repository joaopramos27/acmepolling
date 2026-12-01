package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import org.vaadin.example.dados.Candidato;
import org.vaadin.example.dados.Localidade;
import org.vaadin.example.dados.Voto;

public class VotoPanel extends VerticalLayout implements Atualizavel {

    private final AppACMEPolling app;
    private final Grid<Voto> grid = new Grid<>(Voto.class, false);
    private final ComboBox<Candidato> comboCandidato = new ComboBox<>("Candidato");
    private final ComboBox<Localidade> comboLocalidade = new ComboBox<>("Localidade");

    public VotoPanel(AppACMEPolling app) {
        this.app = app;

        IntegerField campoId = new IntegerField("ID do Voto");
        IntegerField campoHora = new IntegerField("Hora (8 a 17)");
        campoHora.setMin(0);
        campoHora.setMax(23);

        comboCandidato.setItemLabelGenerator(c -> c.getNumero() + " - " + c.getNome() + " (" + c.getSituacao() + ")");
        comboLocalidade.setItemLabelGenerator(l -> l.getCep() + " - " + l.getNome());

        Button btnVotar = new Button("Cadastrar Voto", e -> {
            try {
                if (campoId.isEmpty() || campoHora.isEmpty() || comboCandidato.isEmpty() || comboLocalidade.isEmpty()) {
                    throw new IllegalArgumentException("Preencha todos os campos do voto.");
                }
                app.getCadastroVotos().cadastrar(
                        new Voto(campoId.getValue(), campoHora.getValue(), comboCandidato.getValue(),
                                comboLocalidade.getValue()));
                campoId.clear();
                campoHora.clear();
                atualizar();
                Notification.show("Voto registrado!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show("Voto inválido: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        grid.addColumn(Voto::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Voto::getHora).setHeader("Hora").setAutoWidth(true);
        grid.addColumn(v -> v.getCandidato().getDescricao()).setHeader("Candidato");
        grid.addColumn(v -> v.getLocalidade().getCep() + " - " + v.getLocalidade().getNome()).setHeader("Localidade");

        HorizontalLayout form = new HorizontalLayout(campoId, campoHora, comboCandidato, comboLocalidade, btnVotar);
        form.setAlignItems(Alignment.END);

        add(form, grid);
        atualizar();
    }

    @Override
    public void atualizar() {
        comboCandidato.setItems(app.getCadastroCandidatos().listarTodos());
        comboLocalidade.setItems(app.getCadastroLocalidades().listarTodos());
        grid.setItems(app.getCadastroVotos().listarTodos());
    }
}