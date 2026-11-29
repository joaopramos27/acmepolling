package org.vaadin.example.dados;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Localidade {
    private String cep;
    private String nome;
    private long qtdEleitores;
    private TipoLocalidade tipoLocalidade;
    private List<Candidato> candidatos;

    public Localidade(String cep, String nome, long qtdEleitores, TipoLocalidade tipoLocalidade) {
        this.cep = cep;
        this.nome = nome;
        this.qtdEleitores = qtdEleitores;
        this.tipoLocalidade = tipoLocalidade;
        this.candidatos = new ArrayList<>();
    }

    public void adicionarCandidato(Candidato c) {
        if (c != null && !candidatos.contains(c)) {
            candidatos.add(c);
        }
    }

    public String getCep() {
        return cep;
    }

    public String getNome() {
        return nome;
    }

    public long getQtdEleitores() {
        return qtdEleitores;
    }

    public TipoLocalidade getTipoLocalidade() {
        return tipoLocalidade;
    }

    public List<Candidato> getCandidatos() {
        return Collections.unmodifiableList(candidatos);
    }
}