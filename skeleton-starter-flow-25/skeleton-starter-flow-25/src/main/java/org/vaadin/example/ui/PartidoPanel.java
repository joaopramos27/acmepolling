package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import org.vaadin.example.dados.Partido;
import org.vaadin.example.dados.Candidato;

import java.util.stream.Collectors;

public class PartidoPanel extends VerticalLayout implements Atualizavel {

    private final AppACMEPolling app;
    private final Grid<Partido> grid = new Grid<>(Partido.class, false);

    public PartidoPanel(AppACMEPolling app) {
        this.app = app;

        IntegerField campoCodigo = new IntegerField("Código");
        TextField campoNome = new TextField("Nome do Partido");

        Button btnCadastrar = new Button("Cadastrar Partido", e -> {
            try {
                if (campoCodigo.isEmpty() || campoNome.isEmpty()) {
                    throw new IllegalArgumentException("Preencha código e nome.");
                }
                app.getCadastroPartidos().cadastrar(
                        new Partido(campoCodigo.getValue(), campoNome.getValue().trim()));
                campoCodigo.clear();
                campoNome.clear();
                atualizar();
                Notification.show("Partido cadastrado!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show("Erro: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        grid.addColumn(Partido::getCodigo).setHeader("Código").setAutoWidth(true);
        grid.addColumn(Partido::getNome).setHeader("Nome").setAutoWidth(true);
        grid.addColumn(p -> p.getCandidatos().stream()
                .map(Candidato::getDescricao)
                .collect(Collectors.joining(" | "))).setHeader("Candidatos");

        add(new HorizontalLayout(campoCodigo, campoNome, btnCadastrar), grid);
        atualizar();
    }

    @Override
    public void atualizar() {
        var lista = app.getCadastroPartidos().listarTodos();
        grid.setItems(lista);
        if (lista.isEmpty()) {
            Notification.show("Nenhum partido cadastrado.").addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}