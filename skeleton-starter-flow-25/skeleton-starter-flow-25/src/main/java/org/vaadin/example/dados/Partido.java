package org.vaadin.example.dados;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partido {
    private int codigo;
    private String nome;
    private List<Candidato> candidatos;

    public Partido(int codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
        this.candidatos = new ArrayList<>();
    }

    public void adicionarCandidato(Candidato c) {
        if (c != null && !candidatos.contains(c)) {
            candidatos.add(c);
        }
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public List<Candidato> getCandidatos() {
        return Collections.unmodifiableList(candidatos);
    }
}