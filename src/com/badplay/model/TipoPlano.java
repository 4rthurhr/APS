package com.badplay.model;

public enum TipoPlano {
    BASICO("Básico"),
    PADRAO("Padrão"),
    PREMIUM("Premium");

    private final String descricao;

    TipoPlano(String descricao) {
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
