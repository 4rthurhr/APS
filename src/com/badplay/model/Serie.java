package com.badplay.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Serie extends Conteudo {
    private static final long serialVersionUID = 1L;

    private final List<Temporada> temporadas = new ArrayList<>();

    public Serie(Long id, String titulo, String descricao, Administrador administrador, List<Genero> generos) {
        super(id, titulo, descricao, TipoConteudo.SERIE, administrador, generos);
    }

    public List<Temporada> getTemporadas() {
        return temporadas;
    }

    public void adicionarTemporada(Temporada temporada) {
        temporadas.add(temporada);
        temporadas.sort(Comparator.comparingInt(Temporada::getNumeroTemporada));
    }

    public void removerTemporada(Temporada temporada) {
        temporadas.remove(temporada);
    }

    public int getTotalEpisodios() {
        return temporadas.stream().mapToInt(t -> t.getEpisodios().size()).sum();
    }

    @Override
    public String getResumoDetalhes() {
        return temporadas.size() + " temporada(s) | " + getTotalEpisodios() + " episódio(s)";
    }
}
