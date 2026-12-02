package com.badplay.model;

import java.util.List;

public class Filme extends Conteudo {
    private static final long serialVersionUID = 1L;

    private String urlFilme;
    private int duracao; // em minutos

    public Filme(Long id, String titulo, String descricao, Administrador administrador, List<Genero> generos, String urlFilme, int duracao) {
        super(id, titulo, descricao, TipoConteudo.FILME, administrador, generos);
        this.urlFilme = urlFilme;
        this.duracao = duracao;
    }

    public String getUrlFilme() {
        return urlFilme;
    }

    public void setUrlFilme(String urlFilme) {
        this.urlFilme = urlFilme;
    }

    public int getDuracao() {
        return duracao;
    }

    public void setDuracao(int duracao) {
        this.duracao = duracao;
    }

    @Override
    public String getResumoDetalhes() {
        return duracao + " min | URL: " + urlFilme;
    }
}
