package org.vaadin.example.ui;

import org.vaadin.example.aplicacao.AppACMEPolling;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinService;

import java.util.LinkedHashMap;
import java.util.Map;

@Route("")
public class MainView extends AppLayout {

    private final AppACMEPolling app;
    private final Map<Tab, Component> paginas = new LinkedHashMap<>();

    public MainView() {
        this.app = VaadinService.getCurrent().getContext().getAttribute(
                AppACMEPolling.class,
                () -> {
                    AppACMEPolling novaApp = new AppACMEPolling();
                    novaApp.inicializar();
                    return novaApp;
                }
        );

        H1 titulo = new H1("ACMEPolling");
        titulo.getStyle().set("font-size", "1.25rem").set("margin", "0");
        addToNavbar(new DrawerToggle(), titulo);

        paginas.put(new Tab("Partidos"), new PartidoPanel(app));
        paginas.put(new Tab("Localidades"), new LocalidadePanel(app));
        paginas.put(new Tab("Candidatos"), new CandidatoPanel(app));
        paginas.put(new Tab("Votos"), new VotoPanel(app));
        paginas.put(new Tab("Apuração"), new ApuracaoPanel(app));
        paginas.put(new Tab("Salvar / Carregar"), new PersistenciaPanel(app));

        Tabs menu = new Tabs(paginas.keySet().toArray(new Tab[0]));
        menu.setOrientation(Tabs.Orientation.VERTICAL);
        menu.addSelectedChangeListener(e -> {
            Component pagina = paginas.get(e.getSelectedTab());
            if (pagina instanceof Atualizavel atualizavel) {
                atualizavel.atualizar();
            }
            setContent(pagina);
        });

        setContent(paginas.values().iterator().next());

        Button btnSair = new Button("Finalizar sistema", e -> {
            Notification.show("Encerrando o sistema...");
            new Thread(() -> {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                System.exit(0);
            }).start();
        });
        btnSair.addThemeVariants(ButtonVariant.LUMO_ERROR);

        addToDrawer(menu, btnSair);
    }
}
