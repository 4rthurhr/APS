package com.badplay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

public class Plano implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private TipoPlano tipo;
    private BigDecimal valor;

    public Plano(Long id, TipoPlano tipo, BigDecimal valor) {
        this.id = id;
        this.tipo = tipo;
        this.valor = valor;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoPlano getTipo() {
        return tipo;
    }

    public void setTipo(TipoPlano tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return tipo.getDescricao() + " - R$ " + String.format("%.2f", valor);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Plano plano)) return false;
        return Objects.equals(id, plano.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
