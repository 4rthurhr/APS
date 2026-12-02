package com.badplay.service;

import com.badplay.exception.RecursoNaoEncontradoException;
import com.badplay.exception.ValidacaoException;
import com.badplay.model.*;
import com.badplay.repository.BancoDeDados;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class InteracaoService {
    private final BancoDeDados db = BancoDeDados.getInstance();

    // ==================== HISTÓRICO (RF09 / UC04 / DS02) ====================

    /**
     * RF09 / DS02: Existe um único registro por usuário e conteúdo;
     * assistir de novo apenas atualiza a data e hora.
     */
    public Historico registrarVisualizacao(Usuario usuario, Conteudo conteudo) {
        validarUsuarioEConteudo(usuario, conteudo);

        Optional<Historico> existente = db.getHistoricos().stream()
                .filter(h -> h.getUsuario().equals(usuario) && h.getConteudo().equals(conteudo))
                .findFirst();

        Historico historico;
        if (existente.isPresent()) {
            historico = existente.get();
            historico.setTimestamp(LocalDateTime.now());
        } else {
            historico = new Historico(db.proximoIdHistorico(), usuario, conteudo, LocalDateTime.now());
            db.getHistoricos().add(historico);
        }
        db.salvar();
        return historico;
    }

    public List<Historico> listarHistoricoDoUsuario(Usuario usuario) {
        return db.getHistoricos().stream()
                .filter(h -> h.getUsuario().equals(usuario))
                .sorted(Comparator.comparing(Historico::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    // ==================== AVALIAÇÕES (RF10 / UC05) ====================

    /**
     * RF10 / UC05: Nota de 1 a 5; uma avaliação por usuário e conteúdo (nova nota substitui a anterior).
     */
    public Avaliacao avaliarConteudo(Usuario usuario, Conteudo conteudo, int nota) {
        validarUsuarioEConteudo(usuario, conteudo);
        if (nota < 1 || nota > 5) {
            throw new ValidacaoException("A nota deve estar entre 1 e 5.");
        }

        Optional<Avaliacao> existente = db.getAvaliacoes().stream()
                .filter(a -> a.getUsuario().equals(usuario) && a.getConteudo().equals(conteudo))
                .findFirst();

        Avaliacao avaliacao;
        if (existente.isPresent()) {
            avaliacao = existente.get();
            avaliacao.setNota(nota);
        } else {
            avaliacao = new Avaliacao(db.proximoIdAvaliacao(), usuario, conteudo, nota);
            db.getAvaliacoes().add(avaliacao);
        }
        db.salvar();
        return avaliacao;
    }

    public Optional<Avaliacao> buscarAvaliacao(Usuario usuario, Conteudo conteudo) {
        return db.getAvaliacoes().stream()
                .filter(a -> a.getUsuario().equals(usuario) && a.getConteudo().equals(conteudo))
                .findFirst();
    }

    public double calcularMediaAvaliacoes(Conteudo conteudo) {
        return db.getAvaliacoes().stream()
                .filter(a -> a.getConteudo().equals(conteudo))
                .mapToInt(Avaliacao::getNota)
                .average()
                .orElse(0.0);
    }

    public List<Avaliacao> listarAvaliacoesDoUsuario(Usuario usuario) {
        return db.getAvaliacoes().stream()
                .filter(a -> a.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }

    // ==================== LISTAS DE DESEJO (RF11 / UC06) ====================

    public ListaDesejo criarListaDesejo(Usuario usuario, String nome) {
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado.");
        }
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome da lista de desejo é obrigatório.");
        }
        ListaDesejo lista = new ListaDesejo(db.proximoIdListaDesejo(), nome.trim(), LocalDate.now(), usuario);
        db.getListasDesejo().add(lista);
        db.salvar();
        return lista;
    }

    public void adicionarConteudoNaLista(Long listaId, Conteudo conteudo) {
        if (conteudo == null) {
            throw new RecursoNaoEncontradoException("Conteúdo não encontrado.");
        }
        ListaDesejo lista = buscarListaPorId(listaId);
        if (lista.getConteudos().contains(conteudo)) {
            throw new ValidacaoException("Este conteúdo já está presente na lista \"" + lista.getNome() + "\".");
        }
        lista.getConteudos().add(conteudo);
        db.salvar();
    }

    public void removerConteudoDaLista(Long listaId, Conteudo conteudo) {
        ListaDesejo lista = buscarListaPorId(listaId);
        lista.getConteudos().remove(conteudo);
        db.salvar();
    }

    public void excluirListaDesejo(Long listaId) {
        ListaDesejo lista = buscarListaPorId(listaId);
        db.getListasDesejo().remove(lista);
        db.salvar();
    }

    public ListaDesejo buscarListaPorId(Long id) {
        return db.getListasDesejo().stream()
                .filter(l -> l.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lista de desejo não encontrada."));
    }

    public List<ListaDesejo> listarListasDoUsuario(Usuario usuario) {
        return db.getListasDesejo().stream()
                .filter(l -> l.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }

    // ==================== RECOMENDAÇÕES (RF12 / UC07) ====================

    public Recomendacao registrarRecomendacao(Usuario usuario, Conteudo conteudo, String motivo) {
        validarUsuarioEConteudo(usuario, conteudo);
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacaoException("O motivo da recomendação é obrigatório.");
        }
        Recomendacao recomendacao = new Recomendacao(db.proximoIdRecomendacao(), usuario, conteudo, motivo.trim());
        db.getRecomendacoes().add(recomendacao);
        db.salvar();
        return recomendacao;
    }

    public List<Recomendacao> listarRecomendacoesDoUsuario(Usuario usuario) {
        return db.getRecomendacoes().stream()
                .filter(r -> r.getUsuario().equals(usuario))
                .collect(Collectors.toList());
    }

    public List<Recomendacao> listarTodasRecomendacoes() {
        return List.copyOf(db.getRecomendacoes());
    }

    private void validarUsuarioEConteudo(Usuario usuario, Conteudo conteudo) {
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado.");
        }
        if (conteudo == null) {
            throw new RecursoNaoEncontradoException("Conteúdo não encontrado.");
        }
    }
}
