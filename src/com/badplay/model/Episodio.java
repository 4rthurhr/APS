package com.badplay.model;

import java.io.Serializable;
import java.util.Objects;

public class Episodio implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nomeEpisodio;
    private int numeroEpisodio;
    private int duracao; // em minutos
    private String urlEpisodio;

    public Episodio(Long id, String nomeEpisodio, int numeroEpisodio, int duracao, String urlEpisodio) {
        this.id = id;
        this.nomeEpisodio = nomeEpisodio;
        this.numeroEpisodio = numeroEpisodio;
        this.duracao = duracao;
        this.urlEpisodio = urlEpisodio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeEpisodio() {
        return nomeEpisodio;
    }

    public void setNomeEpisodio(String nomeEpisodio) {
        this.nomeEpisodio = nomeEpisodio;
    }

    public int getNumeroEpisodio() {
        return numeroEpisodio;
    }

    public void setNumeroEpisodio(int numeroEpisodio) {
        this.numeroEpisodio = numeroEpisodio;
    }

    public int getDuracao() {
        return duracao;
    }

    public void setDuracao(int duracao) {
        this.duracao = duracao;
    }

    public String getUrlEpisodio() {
        return urlEpisodio;
    }

    public void setUrlEpisodio(String urlEpisodio) {
        this.urlEpisodio = urlEpisodio;
    }

    @Override
    public String toString() {
        return "Ep. " + numeroEpisodio + " - " + nomeEpisodio + " (" + duracao + " min)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Episodio episodio)) return false;
        return Objects.equals(id, episodio.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
