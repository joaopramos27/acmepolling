package org.vaadin.example.dados;

public abstract class Candidato {
    private int numero;
    private String nome;
    private Partido partido;
    private Localidade localidade;
    private SituacaoCandidato situacao;

    public Candidato(int numero, String nome, Partido partido, Localidade localidade) {
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
        this.localidade = localidade;
        this.situacao = SituacaoCandidato.PRE_CANDIDATO;
    }

    public String getDescricao() {
        return numero + " - " + nome + " - " + situacao;
    }

    public boolean alterarSituacao(SituacaoCandidato novaSituacao) {
        switch (this.situacao) {
            case PRE_CANDIDATO:
                if (novaSituacao == SituacaoCandidato.ELEGIVEL
                        || novaSituacao == SituacaoCandidato.INELEGIVEL
                        || novaSituacao == SituacaoCandidato.REMOVIDO) {
                    this.situacao = novaSituacao;
                    return true;
                }
                return false;
            case INELEGIVEL:
                if (novaSituacao == SituacaoCandidato.ELEGIVEL
                        || novaSituacao == SituacaoCandidato.REMOVIDO) {
                    this.situacao = novaSituacao;
                    return true;
                }
                return false;
            case ELEGIVEL:
                if (novaSituacao == SituacaoCandidato.INELEGIVEL
                        || novaSituacao == SituacaoCandidato.ELEITO
                        || novaSituacao == SituacaoCandidato.NAO_ELEITO
                        || novaSituacao == SituacaoCandidato.REMOVIDO) {
                    this.situacao = novaSituacao;
                    return true;
                }
                return false;
            default:
                return false;
        }
    }

    public int getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public Partido getPartido() {
        return partido;
    }

    public Localidade getLocalidade() {
        return localidade;
    }

    public SituacaoCandidato getSituacao() {
        return situacao;
    }
}