package org.vaadin.example.dados;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class CadastroVotos {
    private Map<Integer, Voto> votos = new TreeMap<>(Comparator.reverseOrder());

    public void cadastrar(Voto voto) {
        if (voto == null) {
            throw new IllegalArgumentException("Voto nulo.");
        }
        if (votos.containsKey(voto.getId())) {
            throw new IllegalArgumentException("ID de voto repetido: " + voto.getId());
        }
        if (voto.getHora() < 8 || voto.getHora() > 17) {
            throw new IllegalArgumentException("Voto fora do horário de votação (8h às 17h).");
        }
        Candidato c = voto.getCandidato();
        Localidade l = voto.getLocalidade();
        if (c == null || l == null) {
            throw new IllegalArgumentException("Candidato ou localidade inválidos.");
        }
        if (c.getSituacao() != SituacaoCandidato.ELEGIVEL) {
            throw new IllegalArgumentException("Candidato não está elegível para receber votos.");
        }
        if (!c.getLocalidade().getCep().equals(l.getCep())) {
            throw new IllegalArgumentException("Candidato pertence a outra localidade.");
        }
        long votosNaLocalidade = votos.values().stream()
                .filter(v -> v.getLocalidade().getCep().equals(l.getCep()))
                .count();
        if (votosNaLocalidade >= l.getQtdEleitores()) {
            throw new IllegalArgumentException("Quantidade de votos excede o número de eleitores da localidade.");
        }
        votos.put(voto.getId(), voto);
    }

    public Collection<Voto> listarTodos() {
        return Collections.unmodifiableCollection(votos.values());
    }

    public void limpar() {
        votos.clear();
    }
}