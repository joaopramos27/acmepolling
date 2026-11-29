package org.vaadin.example.dados;

public enum TipoLocalidade {
    NACIONAL("NACIONAL"),
    ESTADUAL("ESTADUAL"),
    MUNICIPAL("MUNICIPAL");

    private final String descricao;

    TipoLocalidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}