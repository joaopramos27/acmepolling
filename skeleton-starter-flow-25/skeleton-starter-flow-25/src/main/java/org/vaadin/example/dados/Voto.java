package org.vaadin.example.dados;

public class Voto {
    private int id;
    private int hora;
    private Candidato candidato;
    private Localidade localidade;

    public Voto(int id, int hora, Candidato candidato, Localidade localidade) {
        this.id = id;
        this.hora = hora;
        this.candidato = candidato;
        this.localidade = localidade;
    }

    public int getId() {
        return id;
    }

    public int getHora() {
        return hora;
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public Localidade getLocalidade() {
        return localidade;
    }
}
