package com.badplay.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class Temporada implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private int numeroTemporada;
    private final List<Episodio> episodios = new ArrayList<>();

    public Temporada(Long id, int numeroTemporada) {
        this.id = id;
        this.numeroTemporada = numeroTemporada;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumeroTemporada() {
        return numeroTemporada;
    }

    public void setNumeroTemporada(int numeroTemporada) {
        this.numeroTemporada = numeroTemporada;
    }

    public List<Episodio> getEpisodios() {
        return episodios;
    }

    public void adicionarEpisodio(Episodio episodio) {
        episodios.add(episodio);
        episodios.sort(Comparator.comparingInt(Episodio::getNumeroEpisodio));
    }

    public void removerEpisodio(Episodio episodio) {
        episodios.remove(episodio);
    }

    @Override
    public String toString() {
        return "Temporada " + numeroTemporada + " (" + episodios.size() + " ep.)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Temporada temporada)) return false;
        return Objects.equals(id, temporada.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
