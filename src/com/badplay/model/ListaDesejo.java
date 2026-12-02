package com.badplay.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ListaDesejo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private LocalDate dataCriacao;
    private Usuario usuario;
    private final List<Conteudo> conteudos = new ArrayList<>();

    public ListaDesejo(Long id, String nome, LocalDate dataCriacao, Usuario usuario) {
        this.id = id;
        this.nome = nome;
        this.dataCriacao = dataCriacao;
        this.usuario = usuario;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<Conteudo> getConteudos() {
        return conteudos;
    }

    @Override
    public String toString() {
        return nome + " (" + conteudos.size() + " itens)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ListaDesejo that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
