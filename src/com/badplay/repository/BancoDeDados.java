package com.badplay.repository;

import com.badplay.model.*;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositório local em memória com persistência automática em arquivo (.dat),
 * eliminando necessidade de API REST ou servidor externo de banco de dados.
 */
public class BancoDeDados implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String ARQUIVO_DADOS = "badplay_dados.dat";

    private static BancoDeDados instancia;

    private long seqUsuario = 1;
    private long seqAdministrador = 1;
    private long seqPlano = 1;
    private long seqAssinatura = 1;
    private long seqConteudo = 1;
    private long seqTemporada = 1;
    private long seqEpisodio = 1;
    private long seqGenero = 1;
    private long seqHistorico = 1;
    private long seqAvaliacao = 1;
    private long seqListaDesejo = 1;
    private long seqRecomendacao = 1;

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Administrador> administradores = new ArrayList<>();
    private final List<Plano> planos = new ArrayList<>();
    private final List<Assinatura> assinaturas = new ArrayList<>();
    private final List<Conteudo> conteudos = new ArrayList<>();
    private final List<Genero> generos = new ArrayList<>();
    private final List<Historico> historicos = new ArrayList<>();
    private final List<Avaliacao> avaliacoes = new ArrayList<>();
    private final List<ListaDesejo> listasDesejo = new ArrayList<>();
    private final List<Recomendacao> recomendacoes = new ArrayList<>();

    private BancoDeDados() {
    }

    public static synchronized BancoDeDados getInstance() {
        if (instancia == null) {
            instancia = carregarDoDisco();
            if (instancia == null) {
                instancia = new BancoDeDados();
                instancia.carregarDadosIniciais();
                instancia.salvar();
            }
        }
        return instancia;
    }

    public static synchronized void resetarParaTestes() {
        instancia = new BancoDeDados();
        instancia.carregarDadosIniciais();
    }

    private static BancoDeDados carregarDoDisco() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (BancoDeDados) ois.readObject();
        } catch (Exception e) {
            System.err.println("Aviso: não foi possível ler " + ARQUIVO_DADOS + ", recriando base inicial.");
            return null;
        }
    }

    public synchronized void salvar() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Erro ao salvar dados locais: " + e.getMessage());
        }
    }

    private void carregarDadosIniciais() {
        // Administrador padrão
        Administrador admin = new Administrador(proximoIdAdministrador(), "Administrador BadPlay", "admin@badplay.com", "123456");
        administradores.add(admin);

        // Usuário de demonstração
        Usuario user = new Usuario(proximoIdUsuario(), "Arthur Henrique", "usuario@badplay.com", "123456", LocalDate.of(2002, 5, 14));
        usuarios.add(user);

        // Planos padrão (RF07)
        Plano basico = new Plano(proximoIdPlano(), TipoPlano.BASICO, new BigDecimal("19.90"));
        Plano padrao = new Plano(proximoIdPlano(), TipoPlano.PADRAO, new BigDecimal("34.90"));
        Plano premium = new Plano(proximoIdPlano(), TipoPlano.PREMIUM, new BigDecimal("55.90"));
        planos.addAll(List.of(basico, padrao, premium));

        // Gêneros iniciais (RF05)
        Genero acao = new Genero(proximoIdGenero(), "Ação", "Filmes e séries repletos de adrenalina e aventura.");
        Genero ficcao = new Genero(proximoIdGenero(), "Ficção Científica", "Histórias futuristas, espaço e tecnologia.");
        Genero drama = new Genero(proximoIdGenero(), "Drama", "Narrativas intensas focadas em personagens.");
        Genero suspense = new Genero(proximoIdGenero(), "Suspense", "Tramas cheias de tensão e mistério.");
        Genero comedia = new Genero(proximoIdGenero(), "Comédia", "Obras focadas em humor e leveza.");
        generos.addAll(List.of(acao, ficcao, drama, suspense, comedia));

        // Filmes iniciais (RF03)
        Filme interestelar = new Filme(
                proximoIdConteudo(),
                "Interestelar",
                "Uma equipe de exploradores viaja através de um buraco de minhoca no espaço na tentativa de garantir a sobrevivência da humanidade.",
                admin,
                List.of(ficcao, drama),
                "https://badplay.local/watch/interestelar",
                169
        );
        Filme matrix = new Filme(
                proximoIdConteudo(),
                "Matrix",
                "Um programador descobre que a realidade em que vive é uma simulação criada por máquinas.",
                admin,
                List.of(acao, ficcao),
                "https://badplay.local/watch/matrix",
                136
        );
        Filme parasita = new Filme(
                proximoIdConteudo(),
                "Parasita",
                "Toda a família de Ki-taek está desempregada e passa a se infiltrar na rotina de uma família rica.",
                admin,
                List.of(drama, suspense),
                "https://badplay.local/watch/parasita",
                132
        );
        conteudos.addAll(List.of(interestelar, matrix, parasita));

        // Séries iniciais com temporadas e episódios (RF04)
        Serie breakingBad = new Serie(
                proximoIdConteudo(),
                "Breaking Bad",
                "Um professor de química diagnosticado com câncer passa a produzir metanfetamina para garantir o futuro da família.",
                admin,
                List.of(drama, suspense)
        );
        Temporada bbT1 = new Temporada(proximoIdTemporada(), 1);
        bbT1.adicionarEpisodio(new Episodio(proximoIdEpisodio(), "Piloto", 1, 58, "https://badplay.local/watch/bb-s01e01"));
        bbT1.adicionarEpisodio(new Episodio(proximoIdEpisodio(), "Cat's in the Bag...", 2, 48, "https://badplay.local/watch/bb-s01e02"));
        breakingBad.adicionarTemporada(bbT1);

        Temporada bbT2 = new Temporada(proximoIdTemporada(), 2);
        bbT2.adicionarEpisodio(new Episodio(proximoIdEpisodio(), "Seven Thirty-Seven", 1, 47, "https://badplay.local/watch/bb-s02e01"));
        breakingBad.adicionarTemporada(bbT2);

        Serie dark = new Serie(
                proximoIdConteudo(),
                "Dark",
                "O desaparecimento de crianças em uma cidade alemã expõe segredos e conexões entre quatro famílias ao longo de gerações.",
                admin,
                List.of(ficcao, suspense, drama)
        );
        Temporada darkT1 = new Temporada(proximoIdTemporada(), 1);
        darkT1.adicionarEpisodio(new Episodio(proximoIdEpisodio(), "Segredos", 1, 51, "https://badplay.local/watch/dark-s01e01"));
        darkT1.adicionarEpisodio(new Episodio(proximoIdEpisodio(), "Mentiras", 2, 45, "https://badplay.local/watch/dark-s01e02"));
        dark.adicionarTemporada(darkT1);

        conteudos.addAll(List.of(breakingBad, dark));

        // Lista de desejo inicial (RF11)
        ListaDesejo lista = new ListaDesejo(proximoIdListaDesejo(), "Para assistir no fim de semana", LocalDate.now(), user);
        lista.getConteudos().add(interestelar);
        listasDesejo.add(lista);

        // Recomendação inicial (RF12)
        recomendacoes.add(new Recomendacao(proximoIdRecomendacao(), user, dark, "Excelente ficção científica com viagem no tempo e suspense envolvente."));
    }

    public long proximoIdUsuario() { return seqUsuario++; }
    public long proximoIdAdministrador() { return seqAdministrador++; }
    public long proximoIdPlano() { return seqPlano++; }
    public long proximoIdAssinatura() { return seqAssinatura++; }
    public long proximoIdConteudo() { return seqConteudo++; }
    public long proximoIdTemporada() { return seqTemporada++; }
    public long proximoIdEpisodio() { return seqEpisodio++; }
    public long proximoIdGenero() { return seqGenero++; }
    public long proximoIdHistorico() { return seqHistorico++; }
    public long proximoIdAvaliacao() { return seqAvaliacao++; }
    public long proximoIdListaDesejo() { return seqListaDesejo++; }
    public long proximoIdRecomendacao() { return seqRecomendacao++; }

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Administrador> getAdministradores() { return administradores; }
    public List<Plano> getPlanos() { return planos; }
    public List<Assinatura> getAssinaturas() { return assinaturas; }
    public List<Conteudo> getConteudos() { return conteudos; }
    public List<Genero> getGeneros() { return generos; }
    public List<Historico> getHistoricos() { return historicos; }
    public List<Avaliacao> getAvaliacoes() { return avaliacoes; }
    public List<ListaDesejo> getListasDesejo() { return listasDesejo; }
    public List<Recomendacao> getRecomendacoes() { return recomendacoes; }
}
