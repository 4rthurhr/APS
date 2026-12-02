package com.badplay.service;

import com.badplay.exception.RecursoNaoEncontradoException;
import com.badplay.exception.ValidacaoException;
import com.badplay.model.*;
import com.badplay.repository.BancoDeDados;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CatalogoService {
    private final BancoDeDados db = BancoDeDados.getInstance();

    // ==================== GÊNEROS (RF05) ====================

    public Genero criarGenero(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome do gênero é obrigatório.");
        }
        String nomeLimpo = nome.trim();
        boolean duplicado = db.getGeneros().stream()
                .anyMatch(g -> g.getNome().equalsIgnoreCase(nomeLimpo));
        if (duplicado) {
            throw new ValidacaoException("Já existe um gênero com o nome \"" + nomeLimpo + "\".");
        }
        Genero genero = new Genero(db.proximoIdGenero(), nomeLimpo, descricao != null ? descricao.trim() : "");
        db.getGeneros().add(genero);
        db.salvar();
        return genero;
    }

    public Genero atualizarGenero(Long id, String nome, String descricao) {
        Genero genero = buscarGeneroPorId(id);
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome do gênero é obrigatório.");
        }
        String nomeLimpo = nome.trim();
        boolean duplicado = db.getGeneros().stream()
                .anyMatch(g -> !g.getId().equals(id) && g.getNome().equalsIgnoreCase(nomeLimpo));
        if (duplicado) {
            throw new ValidacaoException("Já existe outro gênero com o nome \"" + nomeLimpo + "\".");
        }
        genero.setNome(nomeLimpo);
        genero.setDescricao(descricao != null ? descricao.trim() : "");
        db.salvar();
        return genero;
    }

    public void excluirGenero(Long id) {
        Genero genero = buscarGeneroPorId(id);
        for (Conteudo c : db.getConteudos()) {
            c.getGeneros().remove(genero);
        }
        db.getGeneros().remove(genero);
        db.salvar();
    }

    public Genero buscarGeneroPorId(Long id) {
        return db.getGeneros().stream()
                .filter(g -> g.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gênero não encontrado (ID: " + id + ")."));
    }

    public List<Genero> listarGeneros() {
        return db.getGeneros().stream()
                .sorted(Comparator.comparing(Genero::getNome, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    // ==================== FILMES (RF03 / UC08) ====================

    public Filme criarFilme(String titulo, String descricao, Administrador admin, List<Genero> generos, String urlFilme, int duracao) {
        validarConteudoBase(titulo, admin);
        if (urlFilme == null || urlFilme.isBlank()) {
            throw new ValidacaoException("A URL do filme é obrigatória.");
        }
        if (duracao <= 0) {
            throw new ValidacaoException("A duração do filme deve ser um número positivo (em minutos).");
        }
        Filme filme = new Filme(
                db.proximoIdConteudo(),
                titulo.trim(),
                descricao != null ? descricao.trim() : "",
                admin,
                generos,
                urlFilme.trim(),
                duracao
        );
        db.getConteudos().add(filme);
        db.salvar();
        return filme;
    }

    public Filme atualizarFilme(Long id, String titulo, String descricao, List<Genero> generos, String urlFilme, int duracao) {
        Conteudo conteudo = buscarConteudoPorId(id);
        if (!(conteudo instanceof Filme filme)) {
            throw new ValidacaoException("O conteúdo informado não é um filme.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new ValidacaoException("O título é obrigatório.");
        }
        if (urlFilme == null || urlFilme.isBlank()) {
            throw new ValidacaoException("A URL do filme é obrigatória.");
        }
        if (duracao <= 0) {
            throw new ValidacaoException("A duração do filme deve ser positiva.");
        }
        filme.setTitulo(titulo.trim());
        filme.setDescricao(descricao != null ? descricao.trim() : "");
        filme.setGeneros(generos);
        filme.setUrlFilme(urlFilme.trim());
        filme.setDuracao(duracao);
        db.salvar();
        return filme;
    }

    public List<Filme> listarFilmes() {
        return db.getConteudos().stream()
                .filter(c -> c instanceof Filme)
                .map(c -> (Filme) c)
                .sorted(Comparator.comparing(Conteudo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    // ==================== SÉRIES, TEMPORADAS E EPISÓDIOS (RF04 / UC08) ====================

    public Serie criarSerie(String titulo, String descricao, Administrador admin, List<Genero> generos) {
        validarConteudoBase(titulo, admin);
        Serie serie = new Serie(
                db.proximoIdConteudo(),
                titulo.trim(),
                descricao != null ? descricao.trim() : "",
                admin,
                generos
        );
        db.getConteudos().add(serie);
        db.salvar();
        return serie;
    }

    public Serie atualizarSerie(Long id, String titulo, String descricao, List<Genero> generos) {
        Conteudo conteudo = buscarConteudoPorId(id);
        if (!(conteudo instanceof Serie serie)) {
            throw new ValidacaoException("O conteúdo informado não é uma série.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new ValidacaoException("O título é obrigatório.");
        }
        serie.setTitulo(titulo.trim());
        serie.setDescricao(descricao != null ? descricao.trim() : "");
        serie.setGeneros(generos);
        db.salvar();
        return serie;
    }

    public Temporada adicionarTemporada(Long serieId, int numeroTemporada) {
        if (numeroTemporada <= 0) {
            throw new ValidacaoException("O número da temporada deve ser positivo.");
        }
        Serie serie = buscarSeriePorId(serieId);
        boolean jaExiste = serie.getTemporadas().stream()
                .anyMatch(t -> t.getNumeroTemporada() == numeroTemporada);
        if (jaExiste) {
            throw new ValidacaoException("A temporada " + numeroTemporada + " já existe nesta série.");
        }
        Temporada temporada = new Temporada(db.proximoIdTemporada(), numeroTemporada);
        serie.adicionarTemporada(temporada);
        db.salvar();
        return temporada;
    }

    public void removerTemporada(Long serieId, Long temporadaId) {
        Serie serie = buscarSeriePorId(serieId);
        Temporada temporada = serie.getTemporadas().stream()
                .filter(t -> t.getId().equals(temporadaId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Temporada não encontrada."));
        serie.removerTemporada(temporada);
        db.salvar();
    }

    public Episodio adicionarEpisodio(Long serieId, Long temporadaId, String nome, int numeroEpisodio, int duracao, String url) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome do episódio é obrigatório.");
        }
        if (numeroEpisodio <= 0) {
            throw new ValidacaoException("O número do episódio deve ser positivo.");
        }
        if (duracao <= 0) {
            throw new ValidacaoException("A duração do episódio deve ser positiva.");
        }
        if (url == null || url.isBlank()) {
            throw new ValidacaoException("A URL do episódio é obrigatória.");
        }
        Serie serie = buscarSeriePorId(serieId);
        Temporada temporada = serie.getTemporadas().stream()
                .filter(t -> t.getId().equals(temporadaId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Temporada não encontrada."));

        boolean jaExiste = temporada.getEpisodios().stream()
                .anyMatch(e -> e.getNumeroEpisodio() == numeroEpisodio);
        if (jaExiste) {
            throw new ValidacaoException("O episódio " + numeroEpisodio + " já existe nesta temporada.");
        }

        Episodio episodio = new Episodio(db.proximoIdEpisodio(), nome.trim(), numeroEpisodio, duracao, url.trim());
        temporada.adicionarEpisodio(episodio);
        db.salvar();
        return episodio;
    }

    public void removerEpisodio(Long serieId, Long temporadaId, Long episodioId) {
        Serie serie = buscarSeriePorId(serieId);
        Temporada temporada = serie.getTemporadas().stream()
                .filter(t -> t.getId().equals(temporadaId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Temporada não encontrada."));
        Episodio ep = temporada.getEpisodios().stream()
                .filter(e -> e.getId().equals(episodioId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Episódio não encontrado."));
        temporada.removerEpisodio(ep);
        db.salvar();
    }

    public Serie buscarSeriePorId(Long id) {
        Conteudo c = buscarConteudoPorId(id);
        if (!(c instanceof Serie serie)) {
            throw new RecursoNaoEncontradoException("Série não encontrada (ID: " + id + ").");
        }
        return serie;
    }

    public List<Serie> listarSeries() {
        return db.getConteudos().stream()
                .filter(c -> c instanceof Serie)
                .map(c -> (Serie) c)
                .sorted(Comparator.comparing(Conteudo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    // ==================== CONTEÚDO GERAL E BUSCA (RF06 / UC03) ====================

    public void excluirConteudo(Long id) {
        Conteudo conteudo = buscarConteudoPorId(id);
        db.getConteudos().remove(conteudo);
        db.getHistoricos().removeIf(h -> h.getConteudo().equals(conteudo));
        db.getAvaliacoes().removeIf(a -> a.getConteudo().equals(conteudo));
        db.getRecomendacoes().removeIf(r -> r.getConteudo().equals(conteudo));
        for (ListaDesejo lista : db.getListasDesejo()) {
            lista.getConteudos().remove(conteudo);
        }
        db.salvar();
    }

    public Conteudo buscarConteudoPorId(Long id) {
        return db.getConteudos().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conteúdo não encontrado (ID: " + id + ")."));
    }

    public List<Conteudo> listarTodosConteudos() {
        return db.getConteudos().stream()
                .sorted(Comparator.comparing(Conteudo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * RF06: A busca exige no mínimo 2 caracteres, ignora maiúsculas e retorna em ordem alfabética.
     */
    public List<Conteudo> buscarPorTitulo(String termo) {
        if (termo == null || termo.trim().length() < 2) {
            throw new ValidacaoException("Digite pelo menos 2 caracteres para buscar no catálogo.");
        }
        String filtro = termo.trim().toLowerCase();
        return db.getConteudos().stream()
                .filter(c -> c.getTitulo().toLowerCase().contains(filtro))
                .sorted(Comparator.comparing(Conteudo::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    private void validarConteudoBase(String titulo, Administrador admin) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidacaoException("O título é obrigatório.");
        }
        if (admin == null) {
            throw new RecursoNaoEncontradoException("Administrador não encontrado.");
        }
    }
}
