package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.vaadin.example.dados.Candidato;
import org.vaadin.example.dados.Localidade;
import org.vaadin.example.dados.TipoLocalidade;

import java.util.stream.Collectors;

public class LocalidadePanel extends VerticalLayout implements Atualizavel {

    private final AppACMEPolling app;
    private final Grid<Localidade> grid = new Grid<>(Localidade.class, false);

    public LocalidadePanel(AppACMEPolling app) {
        this.app = app;

        TextField campoCep = new TextField("CEP");
        TextField campoNome = new TextField("Nome");
        TextField campoEleitores = new TextField("Qtd. Eleitores");
        ComboBox<TipoLocalidade> comboTipo = new ComboBox<>("Tipo");
        comboTipo.setItems(TipoLocalidade.values());

        Button btnCadastrar = new Button("Cadastrar Localidade", e -> {
            try {
                if (campoCep.isEmpty() || campoNome.isEmpty() || campoEleitores.isEmpty() || comboTipo.isEmpty()) {
                    throw new IllegalArgumentException("Preencha todos os campos.");
                }
                long eleitores = Long.parseLong(campoEleitores.getValue().trim());
                app.getCadastroLocalidades().cadastrar(
                        new Localidade(campoCep.getValue().trim(), campoNome.getValue().trim(), eleitores, comboTipo.getValue())
                );
                campoCep.clear();
                campoNome.clear();
                campoEleitores.clear();
                comboTipo.clear();
                atualizar();
                Notification.show("Localidade cadastrada!").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (NumberFormatException ex) {
                Notification.show("Erro: quantidade de eleitores deve ser um número inteiro.")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            } catch (Exception ex) {
                Notification.show("Erro: " + ex.getMessage()).addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        grid.addColumn(Localidade::getCep).setHeader("CEP").setAutoWidth(true);
        grid.addColumn(Localidade::getNome).setHeader("Nome").setAutoWidth(true);
        grid.addColumn(Localidade::getQtdEleitores).setHeader("Eleitores").setAutoWidth(true);
        grid.addColumn(Localidade::getTipoLocalidade).setHeader("Tipo").setAutoWidth(true);
        grid.addColumn(l -> l.getCandidatos().stream()
                .map(Candidato::getDescricao)
                .collect(Collectors.joining(" | "))
        ).setHeader("Candidatos");

        HorizontalLayout form = new HorizontalLayout(campoCep, campoNome, campoEleitores, comboTipo, btnCadastrar);
        form.setAlignItems(Alignment.END);

        add(form, grid);
        atualizar();
    }

    @Override
    public void atualizar() {
        var lista = app.getCadastroLocalidades().listarTodos();
        grid.setItems(lista);
        if (lista.isEmpty()) {
            Notification.show("Nenhuma localidade cadastrada.").addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}