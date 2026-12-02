package com.badplay.model;

import java.io.Serializable;
import java.util.Objects;

public class Avaliacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Usuario usuario;
    private Conteudo conteudo;
    private int nota; // 1 a 5

    public Avaliacao(Long id, Usuario usuario, Conteudo conteudo, int nota) {
        this.id = id;
        this.usuario = usuario;
        this.conteudo = conteudo;
        this.nota = nota;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Conteudo getConteudo() {
        return conteudo;
    }

    public void setConteudo(Conteudo conteudo) {
        this.conteudo = conteudo;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Avaliacao avaliacao)) return false;
        return Objects.equals(id, avaliacao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
