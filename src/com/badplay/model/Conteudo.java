package com.badplay.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class Conteudo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String titulo;
    private String descricao;
    private TipoConteudo tipo;
    private Administrador administrador;
    private List<Genero> generos = new ArrayList<>();

    protected Conteudo(Long id, String titulo, String descricao, TipoConteudo tipo, Administrador administrador, List<Genero> generos) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipo = tipo;
        this.administrador = administrador;
        if (generos != null) {
            this.generos = new ArrayList<>(generos);
        }
    }

    public abstract String getResumoDetalhes();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoConteudo getTipo() {
        return tipo;
    }

    public void setTipo(TipoConteudo tipo) {
        this.tipo = tipo;
    }

    public Administrador getAdministrador() {
        return administrador;
    }

    public void setAdministrador(Administrador administrador) {
        this.administrador = administrador;
    }

    public List<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(List<Genero> generos) {
        this.generos = generos != null ? new ArrayList<>(generos) : new ArrayList<>();
    }

    public String getGenerosTexto() {
        if (generos == null || generos.isEmpty()) {
            return "Sem gênero";
        }
        return generos.stream().map(Genero::getNome).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return titulo + " [" + tipo.getDescricao() + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Conteudo conteudo)) return false;
        return Objects.equals(id, conteudo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
