package org.vaadin.example.dados;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class CadastroCandidatos {
    private Map<Integer, Candidato> candidatos = new TreeMap<>(Comparator.reverseOrder());

    public void cadastrar(Candidato candidato) {
        if (candidato == null || candidato.getPartido() == null || candidato.getLocalidade() == null) {
            throw new IllegalArgumentException("Dados do candidato inválidos.");
        }
        if (candidatos.containsKey(candidato.getNumero())) {
            throw new IllegalArgumentException("Já existe candidato com o número " + candidato.getNumero());
        }
        candidatos.put(candidato.getNumero(), candidato);
        candidato.getPartido().adicionarCandidato(candidato);
        candidato.getLocalidade().adicionarCandidato(candidato);
    }

    public Candidato buscarPorNumero(int numero) {
        return candidatos.get(numero);
    }

    public boolean removerLogicamente(int numero) {
        Candidato c = candidatos.get(numero);
        if (c == null)
            return false;
        return c.alterarSituacao(SituacaoCandidato.REMOVIDO);
    }

    public Collection<Candidato> listarTodos() {
        return Collections.unmodifiableCollection(candidatos.values());
    }

    public void limpar() {
        candidatos.clear();
    }
}