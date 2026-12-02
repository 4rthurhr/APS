package com.badplay.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Historico implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Usuario usuario;
    private Conteudo conteudo;
    private LocalDateTime timestamp;

    public Historico(Long id, Usuario usuario, Conteudo conteudo, LocalDateTime timestamp) {
        this.id = id;
        this.usuario = usuario;
        this.conteudo = conteudo;
        this.timestamp = timestamp;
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Historico historico)) return false;
        return Objects.equals(id, historico.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
