package com.badplay.model;

public enum TipoConteudo {
    FILME("Filme"),
    SERIE("Série");

    private final String descricao;

    TipoConteudo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
