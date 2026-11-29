package org.vaadin.example.dados;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public class CadastroPartidos {
    private Map<Integer, Partido> partidos = new TreeMap<>();

    public void cadastrar(Partido partido) {
        if (partido == null || partido.getNome() == null || partido.getNome().isBlank()) {
            throw new IllegalArgumentException("Dados do partido inválidos.");
        }
        if (partidos.containsKey(partido.getCodigo())) {
            throw new IllegalArgumentException("Já existe partido com o código " + partido.getCodigo());
        }
        partidos.put(partido.getCodigo(), partido);
    }

    public Partido buscarPorCodigo(int codigo) {
        return partidos.get(codigo);
    }

    public Collection<Partido> listarTodos() {
        return Collections.unmodifiableCollection(partidos.values());
    }

    public void limpar() {
        partidos.clear();
    }
}
