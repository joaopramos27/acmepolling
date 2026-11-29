package org.vaadin.example.dados;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public class CadastroLocalidades {
    private Map<String, Localidade> localidades = new TreeMap<>();

    public void cadastrar(Localidade localidade) {
        if (localidade == null
                || localidade.getCep() == null || localidade.getCep().isBlank()
                || localidade.getNome() == null || localidade.getNome().isBlank()
                || localidade.getQtdEleitores() <= 0
                || localidade.getTipoLocalidade() == null) {
            throw new IllegalArgumentException("Dados da localidade inválidos.");
        }
        if (localidades.containsKey(localidade.getCep())) {
            throw new IllegalArgumentException("Já existe localidade cadastrada com o CEP " + localidade.getCep());
        }
        localidades.put(localidade.getCep(), localidade);
    }

    public Localidade buscarPorCep(String cep) {
        if (cep == null)
            return null;
        return localidades.get(cep.trim());
    }

    public Collection<Localidade> listarTodos() {
        return Collections.unmodifiableCollection(localidades.values());
    }

    public void limpar() {
        localidades.clear();
    }
}