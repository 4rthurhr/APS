package com.badplay.model;

public enum StatusAssinatura {
    ATIVA("Ativa"),
    CANCELADA("Cancelada"),
    EXPIRADA("Expirada");

    private final String descricao;

    StatusAssinatura(String descricao) {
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
