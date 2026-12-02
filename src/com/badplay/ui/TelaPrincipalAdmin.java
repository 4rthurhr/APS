package com.badplay.ui;

import com.badplay.model.*;
import com.badplay.service.CatalogoService;
import com.badplay.service.InteracaoService;
import com.badplay.service.PlanoAssinaturaService;
import com.badplay.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Painel Administrativo do BadPlay (UC08, UC09, RF02, RF03, RF04, RF05, RF07, RF12).
 */
public class TelaPrincipalAdmin extends JFrame {
    private final Administrador admin;
    private final CatalogoService catalogoService = new CatalogoService();
    private final PlanoAssinaturaService planoService = new PlanoAssinaturaService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final InteracaoService interacaoService = new InteracaoService();

    // Filmes (RF03)
    private final DefaultTableModel modeloFilmes = criarModelo("ID", "Título", "Duração (min)", "Gêneros", "URL");
    private final JTable tabelaFilmes = new JTable(modeloFilmes);
    private List<Filme> filmesExibidos = new ArrayList<>();

    // Séries, Temporadas e Episódios (RF04)
    private final DefaultListModel<Serie> modeloSeries = new DefaultListModel<>();
    private final JList<Serie> listSeries = new JList<>(modeloSeries);
    private final DefaultListModel<Temporada> modeloTemporadas = new DefaultListModel<>();
    private final JList<Temporada> listTemporadas = new JList<>(modeloTemporadas);
    private final DefaultListModel<Episodio> modeloEpisodios = new DefaultListModel<>();
    private final JList<Episodio> listEpisodios = new JList<>(modeloEpisodios);

    // Gêneros (RF05)
    private final DefaultTableModel modeloGeneros = criarModelo("ID", "Nome", "Descrição");
    private final JTable tabelaGeneros = new JTable(modeloGeneros);
    private List<Genero> generosExibidos = new ArrayList<>();

    // Planos (RF07)
    private final DefaultTableModel modeloPlanos = criarModelo("ID", "Tipo", "Valor (R$)");
    private final JTable tabelaPlanos = new JTable(modeloPlanos);
    private List<Plano> planosExibidos = new ArrayList<>();

    // Recomendações e Admins (RF12 / RF02)
    private final JComboBox<Usuario> cbUsuariosRec = new JComboBox<>();
    private final JComboBox<Conteudo> cbConteudosRec = new JComboBox<>();
    private final JTextField tfMotivoRec = TemaUI.criarCampoTexto(24);
    private final DefaultTableModel modeloRecs = criarModelo("ID", "Usuário", "Conteúdo", "Motivo");
    private final JTable tabelaRecs = new JTable(modeloRecs);

    private final DefaultTableModel modeloAdmins = criarModelo("ID", "Nome", "E-mail");
    private final JTable tabelaAdmins = new JTable(modeloAdmins);

    public TelaPrincipalAdmin(Administrador admin) {
        super("BadPlay - Painel do Administrador (" + admin.getNome() + ")");
        this.admin = admin;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.FUNDO_PRINCIPAL);
        root.add(criarBarraSuperior(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(TemaUI.FONTE_SUBTITULO);
        abas.addTab("Filmes (RF03)", criarAbaFilmes());
        abas.addTab("Séries / Temporadas / Episódios (RF04)", criarAbaSeries());
        abas.addTab("Gêneros (RF05)", criarAbaGeneros());
        abas.addTab("Planos (RF07)", criarAbaPlanos());
        abas.addTab("Recomendações e Admins (RF12 / RF02)", criarAbaRecomendacoesEAdmins());

        root.add(abas, BorderLayout.CENTER);
        setContentPane(root);

        recarregarTudo();
    }

    private JPanel criarBarraSuperior() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(TemaUI.FUNDO_CARD);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.BORDA_SUTIL),
                new EmptyBorder(12, 18, 12, 18)
        ));

        JLabel logo = new JLabel("BADPLAY  ADMIN");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(TemaUI.VERMELHO_DESTAQUE);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        direita.setBackground(TemaUI.FUNDO_CARD);
        JLabel lblAdmin = TemaUI.criarLabel("Administrador: " + admin.getNome());
        lblAdmin.setFont(TemaUI.FONTE_SUBTITULO);
        JButton btnSair = TemaUI.criarBotaoSecundario("Sair");
        btnSair.addActionListener(e -> {
            new TelaLogin().setVisible(true);
            dispose();
        });
        direita.add(lblAdmin);
        direita.add(btnSair);

        top.add(logo, BorderLayout.WEST);
        top.add(direita, BorderLayout.EAST);
        return top;
    }

    // ==================== ABA FILMES (RF03) ====================

    private JPanel criarAbaFilmes() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        TemaUI.estilizarTabela(tabelaFilmes);
        tabelaFilmes.getColumnModel().getColumn(0).setMaxWidth(55);
        tabelaFilmes.getColumnModel().getColumn(2).setMaxWidth(110);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnNovo = TemaUI.criarBotaoPrimario("+ Novo Filme");
        JButton btnEditar = TemaUI.criarBotaoSecundario("Editar Selecionado");
        JButton btnExcluir = TemaUI.criarBotaoSecundario("Excluir Selecionado");
        acoes.add(btnNovo);
        acoes.add(btnEditar);
        acoes.add(btnExcluir);

        btnNovo.addActionListener(e -> abrirDialogFilme(null));
        btnEditar.addActionListener(e -> {
            int row = tabelaFilmes.getSelectedRow();
            if (row < 0) {
                TemaUI.mostrarErro(this, "Selecione um filme para editar.");
                return;
            }
            abrirDialogFilme(filmesExibidos.get(row));
        });
        btnExcluir.addActionListener(e -> {
            int row = tabelaFilmes.getSelectedRow();
            if (row < 0) {
                TemaUI.mostrarErro(this, "Selecione um filme para excluir.");
                return;
            }
            Filme f = filmesExibidos.get(row);
            int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir o filme \"" + f.getTitulo() + "\"?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                catalogoService.excluirConteudo(f.getId());
                recarregarTudo();
            }
        });

        panel.add(new JScrollPane(tabelaFilmes), BorderLayout.CENTER);
        panel.add(acoes, BorderLayout.SOUTH);
        return panel;
    }

    private void abrirDialogFilme(Filme existente) {
        JTextField tfTitulo = TemaUI.criarCampoTexto(24);
        JTextArea taDesc = TemaUI.criarAreaTexto(3, 24);
        JTextField tfUrl = TemaUI.criarCampoTexto(24);
        JTextField tfDuracao = TemaUI.criarCampoTexto(10);

        List<Genero> todosGeneros = catalogoService.listarGeneros();
        JList<Genero> listGen = new JList<>(todosGeneros.toArray(new Genero[0]));
        listGen.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listGen.setVisibleRowCount(4);

        if (existente != null) {
            tfTitulo.setText(existente.getTitulo());
            taDesc.setText(existente.getDescricao());
            tfUrl.setText(existente.getUrlFilme());
            tfDuracao.setText(String.valueOf(existente.getDuracao()));
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < todosGeneros.size(); i++) {
                if (existente.getGeneros().contains(todosGeneros.get(i))) {
                    indices.add(i);
                }
            }
            listGen.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Título:"));
        form.add(tfTitulo);
        form.add(TemaUI.criarLabel("Descrição:"));
        form.add(new JScrollPane(taDesc));
        form.add(TemaUI.criarLabel("URL do Filme:"));
        form.add(tfUrl);
        form.add(TemaUI.criarLabel("Duração (minutos):"));
        form.add(tfDuracao);
        form.add(TemaUI.criarLabel("Gêneros (segure Ctrl para selecionar vários):"));
        form.add(new JScrollPane(listGen));

        int opt = JOptionPane.showConfirmDialog(this, form,
                existente == null ? "Cadastrar Filme (RF03)" : "Editar Filme",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt == JOptionPane.OK_OPTION) {
            try {
                int duracao = Integer.parseInt(tfDuracao.getText().trim());
                List<Genero> selecionados = listGen.getSelectedValuesList();
                if (existente == null) {
                    catalogoService.criarFilme(tfTitulo.getText(), taDesc.getText(), admin, selecionados, tfUrl.getText(), duracao);
                } else {
                    catalogoService.atualizarFilme(existente.getId(), tfTitulo.getText(), taDesc.getText(), selecionados, tfUrl.getText(), duracao);
                }
                recarregarTudo();
            } catch (NumberFormatException ex) {
                TemaUI.mostrarErro(this, "Informe uma duração numérica inteira válida (em minutos).");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    // ==================== ABA SÉRIES, TEMPORADAS E EPISÓDIOS (RF04) ====================

    private JPanel criarAbaSeries() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Coluna 1: Séries
        JPanel colSeries = TemaUI.criarCard();
        colSeries.setLayout(new BorderLayout(0, 8));
        colSeries.add(TemaUI.criarTitulo("1. Séries"), BorderLayout.NORTH);
        listSeries.setFont(TemaUI.FONTE_NORMAL);
        listSeries.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) atualizarTemporadas();
        });
        colSeries.add(new JScrollPane(listSeries), BorderLayout.CENTER);

        JPanel btnSeries = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        btnSeries.setBackground(TemaUI.FUNDO_CARD);
        JButton btnNovaSerie = TemaUI.criarBotaoPrimario("+ Série");
        JButton btnEditSerie = TemaUI.criarBotaoSecundario("Editar");
        JButton btnDelSerie = TemaUI.criarBotaoSecundario("Excluir");
        btnSeries.add(btnNovaSerie);
        btnSeries.add(btnEditSerie);
        btnSeries.add(btnDelSerie);
        colSeries.add(btnSeries, BorderLayout.SOUTH);

        btnNovaSerie.addActionListener(e -> abrirDialogSerie(null));
        btnEditSerie.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            if (s == null) { TemaUI.mostrarErro(this, "Selecione uma série."); return; }
            abrirDialogSerie(s);
        });
        btnDelSerie.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            if (s == null) { TemaUI.mostrarErro(this, "Selecione uma série."); return; }
            catalogoService.excluirConteudo(s.getId());
            recarregarTudo();
        });

        // Coluna 2: Temporadas
        JPanel colTemp = TemaUI.criarCard();
        colTemp.setLayout(new BorderLayout(0, 8));
        colTemp.add(TemaUI.criarTitulo("2. Temporadas"), BorderLayout.NORTH);
        listTemporadas.setFont(TemaUI.FONTE_NORMAL);
        listTemporadas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) atualizarEpisodios();
        });
        colTemp.add(new JScrollPane(listTemporadas), BorderLayout.CENTER);

        JPanel btnTemp = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        btnTemp.setBackground(TemaUI.FUNDO_CARD);
        JButton btnNovaTemp = TemaUI.criarBotaoPrimario("+ Temporada");
        JButton btnDelTemp = TemaUI.criarBotaoSecundario("Remover");
        btnTemp.add(btnNovaTemp);
        btnTemp.add(btnDelTemp);
        colTemp.add(btnTemp, BorderLayout.SOUTH);

        btnNovaTemp.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            if (s == null) { TemaUI.mostrarErro(this, "Selecione uma série primeiro."); return; }
            String numStr = JOptionPane.showInputDialog(this, "Número da temporada (positivo):");
            if (numStr != null) {
                try {
                    catalogoService.adicionarTemporada(s.getId(), Integer.parseInt(numStr.trim()));
                    atualizarTemporadas();
                } catch (NumberFormatException ex) {
                    TemaUI.mostrarErro(this, "Número de temporada inválido.");
                } catch (RuntimeException ex) {
                    TemaUI.mostrarErro(this, ex.getMessage());
                }
            }
        });

        btnDelTemp.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            Temporada t = listTemporadas.getSelectedValue();
            if (s == null || t == null) { TemaUI.mostrarErro(this, "Selecione uma temporada."); return; }
            catalogoService.removerTemporada(s.getId(), t.getId());
            atualizarTemporadas();
        });

        // Coluna 3: Episódios
        JPanel colEp = TemaUI.criarCard();
        colEp.setLayout(new BorderLayout(0, 8));
        colEp.add(TemaUI.criarTitulo("3. Episódios"), BorderLayout.NORTH);
        listEpisodios.setFont(TemaUI.FONTE_NORMAL);
        colEp.add(new JScrollPane(listEpisodios), BorderLayout.CENTER);

        JPanel btnEp = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        btnEp.setBackground(TemaUI.FUNDO_CARD);
        JButton btnNovoEp = TemaUI.criarBotaoPrimario("+ Episódio");
        JButton btnDelEp = TemaUI.criarBotaoSecundario("Remover");
        btnEp.add(btnNovoEp);
        btnEp.add(btnDelEp);
        colEp.add(btnEp, BorderLayout.SOUTH);

        btnNovoEp.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            Temporada t = listTemporadas.getSelectedValue();
            if (s == null || t == null) {
                TemaUI.mostrarErro(this, "Selecione uma série e uma temporada primeiro.");
                return;
            }
            abrirDialogEpisodio(s, t);
        });

        btnDelEp.addActionListener(e -> {
            Serie s = listSeries.getSelectedValue();
            Temporada t = listTemporadas.getSelectedValue();
            Episodio ep = listEpisodios.getSelectedValue();
            if (s == null || t == null || ep == null) {
                TemaUI.mostrarErro(this, "Selecione um episódio para remover.");
                return;
            }
            catalogoService.removerEpisodio(s.getId(), t.getId(), ep.getId());
            atualizarEpisodios();
        });

        panel.add(colSeries);
        panel.add(colTemp);
        panel.add(colEp);
        return panel;
    }

    private void abrirDialogSerie(Serie existente) {
        JTextField tfTitulo = TemaUI.criarCampoTexto(24);
        JTextArea taDesc = TemaUI.criarAreaTexto(3, 24);
        List<Genero> todosGeneros = catalogoService.listarGeneros();
        JList<Genero> listGen = new JList<>(todosGeneros.toArray(new Genero[0]));
        listGen.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listGen.setVisibleRowCount(4);

        if (existente != null) {
            tfTitulo.setText(existente.getTitulo());
            taDesc.setText(existente.getDescricao());
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < todosGeneros.size(); i++) {
                if (existente.getGeneros().contains(todosGeneros.get(i))) indices.add(i);
            }
            listGen.setSelectedIndices(indices.stream().mapToInt(Integer::intValue).toArray());
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Título da Série:"));
        form.add(tfTitulo);
        form.add(TemaUI.criarLabel("Descrição:"));
        form.add(new JScrollPane(taDesc));
        form.add(TemaUI.criarLabel("Gêneros (Ctrl para múltiplos):"));
        form.add(new JScrollPane(listGen));

        int opt = JOptionPane.showConfirmDialog(this, form,
                existente == null ? "Nova Série (RF04)" : "Editar Série",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt == JOptionPane.OK_OPTION) {
            try {
                List<Genero> selecionados = listGen.getSelectedValuesList();
                if (existente == null) {
                    catalogoService.criarSerie(tfTitulo.getText(), taDesc.getText(), admin, selecionados);
                } else {
                    catalogoService.atualizarSerie(existente.getId(), tfTitulo.getText(), taDesc.getText(), selecionados);
                }
                recarregarTudo();
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    private void abrirDialogEpisodio(Serie serie, Temporada temporada) {
        JTextField tfNome = TemaUI.criarCampoTexto(22);
        JTextField tfNum = TemaUI.criarCampoTexto(8);
        JTextField tfDur = TemaUI.criarCampoTexto(8);
        JTextField tfUrl = TemaUI.criarCampoTexto(22);

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Nome do Episódio:"));
        form.add(tfNome);
        form.add(TemaUI.criarLabel("Número do Episódio (positivo):"));
        form.add(tfNum);
        form.add(TemaUI.criarLabel("Duração (minutos):"));
        form.add(tfDur);
        form.add(TemaUI.criarLabel("URL do Episódio:"));
        form.add(tfUrl);

        int opt = JOptionPane.showConfirmDialog(this, form, "Novo Episódio", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                int num = Integer.parseInt(tfNum.getText().trim());
                int dur = Integer.parseInt(tfDur.getText().trim());
                catalogoService.adicionarEpisodio(serie.getId(), temporada.getId(), tfNome.getText(), num, dur, tfUrl.getText());
                atualizarEpisodios();
                listTemporadas.repaint();
            } catch (NumberFormatException ex) {
                TemaUI.mostrarErro(this, "Informe números inteiros válidos para número do episódio e duração.");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    // ==================== ABA GÊNEROS (RF05) ====================

    private JPanel criarAbaGeneros() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        TemaUI.estilizarTabela(tabelaGeneros);
        tabelaGeneros.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnNovo = TemaUI.criarBotaoPrimario("+ Novo Gênero");
        JButton btnEditar = TemaUI.criarBotaoSecundario("Editar");
        JButton btnExcluir = TemaUI.criarBotaoSecundario("Excluir");
        acoes.add(btnNovo);
        acoes.add(btnEditar);
        acoes.add(btnExcluir);

        btnNovo.addActionListener(e -> abrirDialogGenero(null));
        btnEditar.addActionListener(e -> {
            int row = tabelaGeneros.getSelectedRow();
            if (row < 0) { TemaUI.mostrarErro(this, "Selecione um gênero."); return; }
            abrirDialogGenero(generosExibidos.get(row));
        });
        btnExcluir.addActionListener(e -> {
            int row = tabelaGeneros.getSelectedRow();
            if (row < 0) { TemaUI.mostrarErro(this, "Selecione um gênero."); return; }
            catalogoService.excluirGenero(generosExibidos.get(row).getId());
            recarregarTudo();
        });

        panel.add(new JScrollPane(tabelaGeneros), BorderLayout.CENTER);
        panel.add(acoes, BorderLayout.SOUTH);
        return panel;
    }

    private void abrirDialogGenero(Genero existente) {
        JTextField tfNome = TemaUI.criarCampoTexto(22);
        JTextField tfDesc = TemaUI.criarCampoTexto(28);
        if (existente != null) {
            tfNome.setText(existente.getNome());
            tfDesc.setText(existente.getDescricao());
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Nome do Gênero (único):"));
        form.add(tfNome);
        form.add(TemaUI.criarLabel("Descrição:"));
        form.add(tfDesc);

        int opt = JOptionPane.showConfirmDialog(this, form,
                existente == null ? "Novo Gênero (RF05)" : "Editar Gênero",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                if (existente == null) {
                    catalogoService.criarGenero(tfNome.getText(), tfDesc.getText());
                } else {
                    catalogoService.atualizarGenero(existente.getId(), tfNome.getText(), tfDesc.getText());
                }
                recarregarTudo();
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    // ==================== ABA PLANOS (RF07 / UC09) ====================

    private JPanel criarAbaPlanos() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        TemaUI.estilizarTabela(tabelaPlanos);
        tabelaPlanos.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnNovo = TemaUI.criarBotaoPrimario("+ Novo Plano");
        JButton btnEditar = TemaUI.criarBotaoSecundario("Editar");
        JButton btnExcluir = TemaUI.criarBotaoSecundario("Excluir");
        acoes.add(btnNovo);
        acoes.add(btnEditar);
        acoes.add(btnExcluir);

        btnNovo.addActionListener(e -> abrirDialogPlano(null));
        btnEditar.addActionListener(e -> {
            int row = tabelaPlanos.getSelectedRow();
            if (row < 0) { TemaUI.mostrarErro(this, "Selecione um plano."); return; }
            abrirDialogPlano(planosExibidos.get(row));
        });
        btnExcluir.addActionListener(e -> {
            int row = tabelaPlanos.getSelectedRow();
            if (row < 0) { TemaUI.mostrarErro(this, "Selecione um plano."); return; }
            try {
                planoService.excluirPlano(planosExibidos.get(row).getId());
                recarregarPlanos();
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        });

        panel.add(new JScrollPane(tabelaPlanos), BorderLayout.CENTER);
        panel.add(acoes, BorderLayout.SOUTH);
        return panel;
    }

    private void abrirDialogPlano(Plano existente) {
        JComboBox<TipoPlano> cbTipo = new JComboBox<>(TipoPlano.values());
        JTextField tfValor = TemaUI.criarCampoTexto(12);
        if (existente != null) {
            cbTipo.setSelectedItem(existente.getTipo());
            tfValor.setText(existente.getValor().toPlainString());
        }
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Tipo do Plano:"));
        form.add(cbTipo);
        form.add(TemaUI.criarLabel("Valor mensal (ex: 39.90):"));
        form.add(tfValor);

        int opt = JOptionPane.showConfirmDialog(this, form,
                existente == null ? "Novo Plano (RF07)" : "Editar Plano",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                BigDecimal valor = new BigDecimal(tfValor.getText().trim().replace(",", "."));
                TipoPlano tipo = (TipoPlano) cbTipo.getSelectedItem();
                if (existente == null) {
                    planoService.criarPlano(tipo, valor);
                } else {
                    planoService.atualizarPlano(existente.getId(), tipo, valor);
                }
                recarregarPlanos();
            } catch (NumberFormatException ex) {
                TemaUI.mostrarErro(this, "Informe um valor numérico válido.");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    // ==================== ABA RECOMENDAÇÕES E ADMINS (RF12 / RF02) ====================

    private JPanel criarAbaRecomendacoesEAdmins() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 14));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Topo: Recomendações
        JPanel secRec = TemaUI.criarCard();
        secRec.setLayout(new BorderLayout(0, 8));

        JPanel formRec = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formRec.setBackground(TemaUI.FUNDO_CARD);
        formRec.add(TemaUI.criarLabel("Usuário:"));
        formRec.add(cbUsuariosRec);
        formRec.add(TemaUI.criarLabel("Conteúdo:"));
        formRec.add(cbConteudosRec);
        formRec.add(TemaUI.criarLabel("Motivo:"));
        formRec.add(tfMotivoRec);
        JButton btnAddRec = TemaUI.criarBotaoPrimario("Recomendar");
        formRec.add(btnAddRec);

        btnAddRec.addActionListener(e -> {
            try {
                Usuario u = (Usuario) cbUsuariosRec.getSelectedItem();
                Conteudo c = (Conteudo) cbConteudosRec.getSelectedItem();
                interacaoService.registrarRecomendacao(u, c, tfMotivoRec.getText());
                tfMotivoRec.setText("");
                recarregarRecomendacoes();
                TemaUI.mostrarSucesso(this, "Recomendação registrada com sucesso!");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        });

        TemaUI.estilizarTabela(tabelaRecs);
        secRec.add(formRec, BorderLayout.NORTH);
        secRec.add(new JScrollPane(tabelaRecs), BorderLayout.CENTER);

        // Base: Administradores (RF02)
        JPanel secAdmin = TemaUI.criarCard();
        secAdmin.setLayout(new BorderLayout(0, 8));

        JPanel topAdmin = new JPanel(new BorderLayout());
        topAdmin.setBackground(TemaUI.FUNDO_CARD);
        topAdmin.add(TemaUI.criarTitulo("Administradores Cadastrados (RF02)"), BorderLayout.WEST);
        JButton btnNovoAdmin = TemaUI.criarBotaoPrimario("+ Cadastrar Administrador");
        topAdmin.add(btnNovoAdmin, BorderLayout.EAST);

        btnNovoAdmin.addActionListener(e -> abrirDialogNovoAdmin());

        TemaUI.estilizarTabela(tabelaAdmins);
        secAdmin.add(topAdmin, BorderLayout.NORTH);
        secAdmin.add(new JScrollPane(tabelaAdmins), BorderLayout.CENTER);

        panel.add(secRec);
        panel.add(secAdmin);
        return panel;
    }

    private void abrirDialogNovoAdmin() {
        JTextField tfNome = TemaUI.criarCampoTexto(22);
        JTextField tfEmail = TemaUI.criarCampoTexto(22);
        JPasswordField pfSenha = TemaUI.criarCampoSenha(22);

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.setBackground(TemaUI.FUNDO_CARD);
        form.add(TemaUI.criarLabel("Nome:"));
        form.add(tfNome);
        form.add(TemaUI.criarLabel("E-mail (único):"));
        form.add(tfEmail);
        form.add(TemaUI.criarLabel("Senha (mínimo 6 caracteres):"));
        form.add(pfSenha);

        int opt = JOptionPane.showConfirmDialog(this, form, "Cadastrar Administrador (RF02)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                usuarioService.cadastrarAdministrador(tfNome.getText(), tfEmail.getText(), new String(pfSenha.getPassword()));
                recarregarAdmins();
                TemaUI.mostrarSucesso(this, "Administrador cadastrado com sucesso!");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }

    // ==================== RECARGA DE DADOS ====================

    private void recarregarTudo() {
        recarregarFilmes();
        recarregarSeries();
        recarregarGeneros();
        recarregarPlanos();
        recarregarRecomendacoes();
        recarregarAdmins();
    }

    private void recarregarFilmes() {
        filmesExibidos = catalogoService.listarFilmes();
        modeloFilmes.setRowCount(0);
        for (Filme f : filmesExibidos) {
            modeloFilmes.addRow(new Object[]{
                    f.getId(), f.getTitulo(), f.getDuracao(), f.getGenerosTexto(), f.getUrlFilme()
            });
        }
    }

    private void recarregarSeries() {
        Serie selAntes = listSeries.getSelectedValue();
        modeloSeries.clear();
        for (Serie s : catalogoService.listarSeries()) {
            modeloSeries.addElement(s);
        }
        if (selAntes != null && modeloSeries.contains(selAntes)) {
            listSeries.setSelectedValue(selAntes, true);
        } else if (!modeloSeries.isEmpty()) {
            listSeries.setSelectedIndex(0);
        }
        atualizarTemporadas();
    }

    private void atualizarTemporadas() {
        modeloTemporadas.clear();
        modeloEpisodios.clear();
        Serie s = listSeries.getSelectedValue();
        if (s == null) return;
        for (Temporada t : s.getTemporadas()) {
            modeloTemporadas.addElement(t);
        }
        if (!modeloTemporadas.isEmpty()) {
            listTemporadas.setSelectedIndex(0);
        }
        atualizarEpisodios();
    }

    private void atualizarEpisodios() {
        modeloEpisodios.clear();
        Temporada t = listTemporadas.getSelectedValue();
        if (t == null) return;
        for (Episodio ep : t.getEpisodios()) {
            modeloEpisodios.addElement(ep);
        }
    }

    private void recarregarGeneros() {
        generosExibidos = catalogoService.listarGeneros();
        modeloGeneros.setRowCount(0);
        for (Genero g : generosExibidos) {
            modeloGeneros.addRow(new Object[]{g.getId(), g.getNome(), g.getDescricao()});
        }
    }

    private void recarregarPlanos() {
        planosExibidos = planoService.listarPlanos();
        modeloPlanos.setRowCount(0);
        for (Plano p : planosExibidos) {
            modeloPlanos.addRow(new Object[]{p.getId(), p.getTipo().getDescricao(), String.format("%.2f", p.getValor())});
        }
    }

    private void recarregarRecomendacoes() {
        cbUsuariosRec.removeAllItems();
        for (Usuario u : usuarioService.listarUsuarios()) cbUsuariosRec.addItem(u);

        cbConteudosRec.removeAllItems();
        for (Conteudo c : catalogoService.listarTodosConteudos()) cbConteudosRec.addItem(c);

        modeloRecs.setRowCount(0);
        for (Recomendacao r : interacaoService.listarTodasRecomendacoes()) {
            modeloRecs.addRow(new Object[]{r.getId(), r.getUsuario().getNome(), r.getConteudo().getTitulo(), r.getMotivo()});
        }
    }

    private void recarregarAdmins() {
        modeloAdmins.setRowCount(0);
        for (Administrador a : usuarioService.listarAdministradores()) {
            modeloAdmins.addRow(new Object[]{a.getId(), a.getNome(), a.getEmail()});
        }
    }

    private static DefaultTableModel criarModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
