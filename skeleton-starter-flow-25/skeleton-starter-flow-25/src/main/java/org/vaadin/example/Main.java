package org.vaadin.example;

import org.vaadin.example.aplicacao.AppACMEPolling;

public class Main {
    public static void main(String[] args) {
        try {
            AppACMEPolling app = new AppACMEPolling();
            app.inicializar();

            System.out.println("ACMEPolling inicializado com sucesso!");
            System.out.println("Partidos carregados: " + app.getCadastroPartidos().listarTodos().size());
            System.out.println("Localidades carregadas: " + app.getCadastroLocalidades().listarTodos().size());
            System.out.println("Candidatos carregados: " + app.getCadastroCandidatos().listarTodos().size());
            System.out.println("Votos válidos carregados: " + app.getCadastroVotos().listarTodos().size());
            System.out.println(
                    "Para abrir a interface gráfica Vaadin, execute '.\\mvnw.cmd' (ou './mvnw') e acesse http://localhost:8080");
        } catch (Exception e) {
            System.err.println("Erro ao inicializar o sistema: " + e.getMessage());
        }
    }
}