package com.badplay.ui;

import com.badplay.model.*;
import com.badplay.service.CatalogoService;
import com.badplay.service.InteracaoService;
import com.badplay.service.PlanoAssinaturaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Janela principal do Usuário (T02, T03, T04, T05 e abas de Histórico, Avaliações e Recomendações).
 */
public class TelaPrincipalUsuario extends JFrame {
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Usuario usuario;
    private final CatalogoService catalogoService = new CatalogoService();
    private final PlanoAssinaturaService planoService = new PlanoAssinaturaService();
    private final InteracaoService interacaoService = new InteracaoService();

    // Header
    private final JLabel lblStatusAssinatura = TemaUI.criarLabel("");

    // Aba Catálogo (T03)
    private final JTextField tfBusca = TemaUI.criarCampoTexto(24);
    private final JTextField tfBuscaId = TemaUI.criarCampoTexto(6);
    private final DefaultTableModel modeloCatalogo = criarModeloNaoEditavel("ID", "Título", "Tipo", "Gêneros", "Detalhes");
    private final JTable tabelaCatalogo = new JTable(modeloCatalogo);
    private List<Conteudo> conteudosExibidos = new ArrayList<>();

    // Aba Planos e Assinatura (T02)
    private final JComboBox<Plano> cbPlanos = new JComboBox<>();
    private final JTextField tfCartao = TemaUI.criarCampoTexto(20);
    private final JTextField tfTitular = TemaUI.criarCampoTexto(20);
    private final JTextField tfCvv = TemaUI.criarCampoTexto(6);
    private final DefaultTableModel modeloAssinaturas = criarModeloNaoEditavel("ID", "Plano", "Valor", "Início", "Validade", "Status");
    private final JTable tabelaAssinaturas = new JTable(modeloAssinaturas);

    // Aba Minhas Listas (T05)
    private final DefaultListModel<ListaDesejo> modeloListas = new DefaultListModel<>();
    private final JList<ListaDesejo> jListListas = new JList<>(modeloListas);
    private final DefaultTableModel modeloItensLista = criarModeloNaoEditavel("ID", "Título", "Tipo", "Gêneros");
    private final JTable tabelaItensLista = new JTable(modeloItensLista);

    // Aba Histórico e Avaliações
    private final DefaultTableModel modeloHistorico = criarModeloNaoEditavel("Conteúdo", "Tipo", "Último Acesso");
    private final JTable tabelaHistorico = new JTable(modeloHistorico);
    private final DefaultTableModel modeloAvaliacoes = criarModeloNaoEditavel("Conteúdo", "Tipo", "Nota");
    private final JTable tabelaAvaliacoes = new JTable(modeloAvaliacoes);

    // Aba Recomendações
    private final DefaultTableModel modeloRecomendacoes = criarModeloNaoEditavel("ID Conteúdo", "Título", "Tipo", "Motivo");
    private final JTable tabelaRecomendacoes = new JTable(modeloRecomendacoes);
    private List<Recomendacao> recomendacoesExibidas = new ArrayList<>();

    public TelaPrincipalUsuario(Usuario usuario) {
        super("BadPlay - Área do Usuário (" + usuario.getNome() + ")");
        this.usuario = usuario;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.FUNDO_PRINCIPAL);

        root.add(criarBarraSuperior(), BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(TemaUI.FONTE_SUBTITULO);
        abas.addTab("Catálogo e Busca (T03)", criarAbaCatalogo());
        abas.addTab("Planos e Assinatura (T02)", criarAbaPlanos());
        abas.addTab("Minhas Listas (T05)", criarAbaListas());
        abas.addTab("Histórico e Avaliações", criarAbaHistoricoAvaliacoes());
        abas.addTab("Recomendações", criarAbaRecomendacoes());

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

        JLabel logo = new JLabel("BADPLAY");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(TemaUI.VERMELHO_DESTAQUE);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        direita.setBackground(TemaUI.FUNDO_CARD);

        JLabel lblUsuario = TemaUI.criarLabel("Olá, " + usuario.getNome());
        lblUsuario.setFont(TemaUI.FONTE_SUBTITULO);

        JButton btnSair = TemaUI.criarBotaoSecundario("Sair");
        btnSair.addActionListener(e -> {
            new TelaLogin().setVisible(true);
            dispose();
        });

        direita.add(lblStatusAssinatura);
        direita.add(lblUsuario);
        direita.add(btnSair);

        top.add(logo, BorderLayout.WEST);
        top.add(direita, BorderLayout.EAST);
        return top;
    }

    // ==================== ABA CATÁLOGO (T03 / RF06 / UC03) ====================

    private JPanel criarAbaCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel barraBusca = TemaUI.criarCard();
        barraBusca.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        barraBusca.add(TemaUI.criarLabel("Buscar por título:"));
        barraBusca.add(tfBusca);

        JButton btnBuscar = TemaUI.criarBotaoPrimario("Buscar");
        JButton btnTodos = TemaUI.criarBotaoSecundario("Mostrar Todos");
        barraBusca.add(btnBuscar);
        barraBusca.add(btnTodos);

        barraBusca.add(Box.createHorizontalStrut(16));
        barraBusca.add(TemaUI.criarLabel("ID:"));
        barraBusca.add(tfBuscaId);
        JButton btnBuscarId = TemaUI.criarBotaoSecundario("Consultar ID");
        barraBusca.add(btnBuscarId);

        TemaUI.estilizarTabela(tabelaCatalogo);
        tabelaCatalogo.getColumnModel().getColumn(0).setMaxWidth(55);
        tabelaCatalogo.getColumnModel().getColumn(2).setMaxWidth(85);

        JScrollPane sp = new JScrollPane(tabelaCatalogo);
        sp.setBorder(BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnDetalhes = TemaUI.criarBotaoPrimario("Abrir Detalhes / Assistir / Avaliar (T04)");
        rodape.add(btnDetalhes);

        btnBuscar.addActionListener(e -> {
            try {
                carregarCatalogo(catalogoService.buscarPorTitulo(tfBusca.getText()));
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        });

        btnTodos.addActionListener(e -> {
            tfBusca.setText("");
            tfBuscaId.setText("");
            carregarCatalogo(catalogoService.listarTodosConteudos());
        });

        btnBuscarId.addActionListener(e -> {
            try {
                long id = Long.parseLong(tfBuscaId.getText().trim());
                Conteudo c = catalogoService.buscarConteudoPorId(id);
                carregarCatalogo(List.of(c));
            } catch (NumberFormatException ex) {
                TemaUI.mostrarErro(this, "Informe um ID numérico válido.");
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        });

        btnDetalhes.addActionListener(e -> abrirDetalheSelecionadoCatalogo());

        tabelaCatalogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalheSelecionadoCatalogo();
                }
            }
        });

        panel.add(barraBusca, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        panel.add(rodape, BorderLayout.SOUTH);
        return panel;
    }

    private void abrirDetalheSelecionadoCatalogo() {
        int linha = tabelaCatalogo.getSelectedRow();
        if (linha < 0 || linha >= conteudosExibidos.size()) {
            TemaUI.mostrarErro(this, "Selecione um conteúdo na tabela primeiro.");
            return;
        }
        Conteudo selecionado = conteudosExibidos.get(linha);
        new DialogDetalheConteudo(this, usuario, selecionado, interacaoService, this::recarregarInteracoes).setVisible(true);
    }

    // ==================== ABA PLANOS E ASSINATURA (T02 / RF08 / UC02) ====================

    private JPanel criarAbaPlanos() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel formCard = TemaUI.criarCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(TemaUI.criarLabel("Escolha o Plano:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cbPlanos.setFont(TemaUI.FONTE_NORMAL);
        formCard.add(cbPlanos, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(TemaUI.criarLabel("Número do Cartão (16 dígitos):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        formCard.add(tfCartao, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(TemaUI.criarLabel("Titular do Cartão:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formCard.add(tfTitular, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(TemaUI.criarLabel("CVV (3 ou 4 dígitos):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.4;
        formCard.add(tfCvv, gbc);

        JButton btnAssinar = TemaUI.criarBotaoPrimario("Assinar Plano (30 dias)");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        formCard.add(btnAssinar, gbc);

        btnAssinar.addActionListener(e -> {
            Plano plano = (Plano) cbPlanos.getSelectedItem();
            DadosPagamento pag = new DadosPagamento(tfCartao.getText(), tfTitular.getText(), tfCvv.getText());
            try {
                Assinatura nova = planoService.assinarPlano(usuario, plano, pag);
                tfCartao.setText("");
                tfTitular.setText("");
                tfCvv.setText("");
                recarregarAssinaturas();
                TemaUI.mostrarSucesso(this, "Assinatura do plano " + nova.getPlano().getTipo().getDescricao()
                        + " ativada!\nVálida até: " + nova.getDataFim().format(FMT_DATA));
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        });

        TemaUI.estilizarTabela(tabelaAssinaturas);
        JScrollPane sp = new JScrollPane(tabelaAssinaturas);
        sp.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Minhas Assinaturas (Assinar novo plano cancela a ATIVA anterior)",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ==================== ABA MINHAS LISTAS (T05 / RF11 / UC06) ====================

    private JPanel criarAbaListas() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Esquerda: listas do usuário
        JPanel esq = TemaUI.criarCard();
        esq.setLayout(new BorderLayout(0, 10));
        esq.setPreferredSize(new Dimension(280, 0));
        esq.add(TemaUI.criarTitulo("Listas de Desejo"), BorderLayout.NORTH);

        jListListas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jListListas.setFont(TemaUI.FONTE_NORMAL);
        jListListas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarItensDaListaSelecionada();
            }
        });
        esq.add(new JScrollPane(jListListas), BorderLayout.CENTER);

        JPanel botoesLista = new JPanel(new GridLayout(1, 2, 8, 0));
        botoesLista.setBackground(TemaUI.FUNDO_CARD);
        JButton btnNovaLista = TemaUI.criarBotaoPrimario("+ Nova");
        JButton btnExcluirLista = TemaUI.criarBotaoSecundario("Excluir");
        botoesLista.add(btnNovaLista);
        botoesLista.add(btnExcluirLista);
        esq.add(botoesLista, BorderLayout.SOUTH);

        btnNovaLista.addActionListener(e -> {
            String nome = JOptionPane.showInputDialog(this, "Nome da nova lista de desejo:");
            if (nome != null) {
                try {
                    interacaoService.criarListaDesejo(usuario, nome);
                    recarregarListas();
                } catch (RuntimeException ex) {
                    TemaUI.mostrarErro(this, ex.getMessage());
                }
            }
        });

        btnExcluirLista.addActionListener(e -> {
            ListaDesejo sel = jListListas.getSelectedValue();
            if (sel == null) {
                TemaUI.mostrarErro(this, "Selecione uma lista para excluir.");
                return;
            }
            interacaoService.excluirListaDesejo(sel.getId());
            recarregarListas();
        });

        // Direita: conteúdos da lista selecionada
        JPanel dir = new JPanel(new BorderLayout(0, 10));
        dir.setBackground(TemaUI.FUNDO_PRINCIPAL);
        TemaUI.estilizarTabela(tabelaItensLista);
        JScrollPane spItens = new JScrollPane(tabelaItensLista);
        spItens.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Conteúdos na Lista Selecionada",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));

        JPanel acoesItens = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoesItens.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnAbrirItem = TemaUI.criarBotaoPrimario("Ver Detalhes (T04)");
        JButton btnRemoverItem = TemaUI.criarBotaoSecundario("Remover da Lista");
        acoesItens.add(btnRemoverItem);
        acoesItens.add(btnAbrirItem);

        btnRemoverItem.addActionListener(e -> {
            ListaDesejo lista = jListListas.getSelectedValue();
            int linha = tabelaItensLista.getSelectedRow();
            if (lista == null || linha < 0 || linha >= lista.getConteudos().size()) {
                TemaUI.mostrarErro(this, "Selecione uma lista e um conteúdo para remover.");
                return;
            }
            Conteudo c = lista.getConteudos().get(linha);
            interacaoService.removerConteudoDaLista(lista.getId(), c);
            recarregarListas();
        });

        btnAbrirItem.addActionListener(e -> {
            ListaDesejo lista = jListListas.getSelectedValue();
            int linha = tabelaItensLista.getSelectedRow();
            if (lista == null || linha < 0 || linha >= lista.getConteudos().size()) {
                TemaUI.mostrarErro(this, "Selecione um conteúdo da lista.");
                return;
            }
            Conteudo c = lista.getConteudos().get(linha);
            new DialogDetalheConteudo(this, usuario, c, interacaoService, this::recarregarInteracoes).setVisible(true);
        });

        dir.add(spItens, BorderLayout.CENTER);
        dir.add(acoesItens, BorderLayout.SOUTH);

        panel.add(esq, BorderLayout.WEST);
        panel.add(dir, BorderLayout.CENTER);
        return panel;
    }

    // ==================== ABA HISTÓRICO E AVALIAÇÕES (RF09 / RF10) ====================

    private JPanel criarAbaHistoricoAvaliacoes() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 14, 0));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        TemaUI.estilizarTabela(tabelaHistorico);
        JScrollPane spHist = new JScrollPane(tabelaHistorico);
        spHist.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Histórico de Visualização (RF09)",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));

        TemaUI.estilizarTabela(tabelaAvaliacoes);
        JScrollPane spAval = new JScrollPane(tabelaAvaliacoes);
        spAval.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Minhas Avaliações (RF10)",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));

        panel.add(spHist);
        panel.add(spAval);
        return panel;
    }

    // ==================== ABA RECOMENDAÇÕES (RF12 / UC07) ====================

    private JPanel criarAbaRecomendacoes() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(TemaUI.FUNDO_PRINCIPAL);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        TemaUI.estilizarTabela(tabelaRecomendacoes);
        tabelaRecomendacoes.getColumnModel().getColumn(0).setMaxWidth(90);
        tabelaRecomendacoes.getColumnModel().getColumn(2).setMaxWidth(90);
        JScrollPane sp = new JScrollPane(tabelaRecomendacoes);
        sp.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Recomendações para Você (RF12)",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnVer = TemaUI.criarBotaoPrimario("Abrir Conteúdo Recomendado");
        btnVer.addActionListener(e -> {
            int linha = tabelaRecomendacoes.getSelectedRow();
            if (linha < 0 || linha >= recomendacoesExibidas.size()) {
                TemaUI.mostrarErro(this, "Selecione uma recomendação na tabela.");
                return;
            }
            Conteudo c = recomendacoesExibidas.get(linha).getConteudo();
            new DialogDetalheConteudo(this, usuario, c, interacaoService, this::recarregarInteracoes).setVisible(true);
        });
        rodape.add(btnVer);

        panel.add(sp, BorderLayout.CENTER);
        panel.add(rodape, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== RECARGA DE DADOS ====================

    private void recarregarTudo() {
        carregarCatalogo(catalogoService.listarTodosConteudos());
        recarregarPlanos();
        recarregarAssinaturas();
        recarregarInteracoes();
    }

    private void recarregarInteracoes() {
        recarregarListas();
        recarregarHistoricoEAvaliacoes();
        recarregarRecomendacoes();
    }

    private void carregarCatalogo(List<Conteudo> lista) {
        conteudosExibidos = lista;
        modeloCatalogo.setRowCount(0);
        for (Conteudo c : lista) {
            modeloCatalogo.addRow(new Object[]{
                    c.getId(), c.getTitulo(), c.getTipo().getDescricao(), c.getGenerosTexto(), c.getResumoDetalhes()
            });
        }
    }

    private void recarregarPlanos() {
        cbPlanos.removeAllItems();
        for (Plano p : planoService.listarPlanos()) {
            cbPlanos.addItem(p);
        }
    }

    private void recarregarAssinaturas() {
        Optional<Assinatura> ativa = planoService.buscarAssinaturaAtiva(usuario);
        if (ativa.isPresent()) {
            Assinatura a = ativa.get();
            lblStatusAssinatura.setText("Plano Ativo: " + a.getPlano().getTipo().getDescricao()
                    + " (até " + a.getDataFim().format(FMT_DATA) + ")");
            lblStatusAssinatura.setForeground(TemaUI.VERDE_SUCESSO);
        } else {
            lblStatusAssinatura.setText("Sem assinatura ativa");
            lblStatusAssinatura.setForeground(TemaUI.TEXTO_SECUNDARIO);
        }

        modeloAssinaturas.setRowCount(0);
        for (Assinatura a : planoService.listarAssinaturasDoUsuario(usuario)) {
            modeloAssinaturas.addRow(new Object[]{
                    a.getId(),
                    a.getPlano().getTipo().getDescricao(),
                    String.format("R$ %.2f", a.getPlano().getValor()),
                    a.getDataInicio().format(FMT_DATA),
                    a.getDataFim().format(FMT_DATA),
                    a.getStatus().getDescricao()
            });
        }
    }

    private void recarregarListas() {
        ListaDesejo selecionadaAntes = jListListas.getSelectedValue();
        modeloListas.clear();
        for (ListaDesejo l : interacaoService.listarListasDoUsuario(usuario)) {
            modeloListas.addElement(l);
        }
        if (selecionadaAntes != null && modeloListas.contains(selecionadaAntes)) {
            jListListas.setSelectedValue(selecionadaAntes, true);
        } else if (!modeloListas.isEmpty()) {
            jListListas.setSelectedIndex(0);
        }
        atualizarItensDaListaSelecionada();
    }

    private void atualizarItensDaListaSelecionada() {
        modeloItensLista.setRowCount(0);
        ListaDesejo sel = jListListas.getSelectedValue();
        if (sel == null) return;
        for (Conteudo c : sel.getConteudos()) {
            modeloItensLista.addRow(new Object[]{
                    c.getId(), c.getTitulo(), c.getTipo().getDescricao(), c.getGenerosTexto()
            });
        }
    }

    private void recarregarHistoricoEAvaliacoes() {
        modeloHistorico.setRowCount(0);
        for (Historico h : interacaoService.listarHistoricoDoUsuario(usuario)) {
            modeloHistorico.addRow(new Object[]{
                    h.getConteudo().getTitulo(),
                    h.getConteudo().getTipo().getDescricao(),
                    h.getTimestamp().format(FMT_DATA_HORA)
            });
        }

        modeloAvaliacoes.setRowCount(0);
        for (Avaliacao a : interacaoService.listarAvaliacoesDoUsuario(usuario)) {
            modeloAvaliacoes.addRow(new Object[]{
                    a.getConteudo().getTitulo(),
                    a.getConteudo().getTipo().getDescricao(),
                    "★ " + a.getNota() + " / 5"
            });
        }
    }

    private void recarregarRecomendacoes() {
        recomendacoesExibidas = interacaoService.listarRecomendacoesDoUsuario(usuario);
        modeloRecomendacoes.setRowCount(0);
        for (Recomendacao r : recomendacoesExibidas) {
            modeloRecomendacoes.addRow(new Object[]{
                    r.getConteudo().getId(),
                    r.getConteudo().getTitulo(),
                    r.getConteudo().getTipo().getDescricao(),
                    r.getMotivo()
            });
        }
    }

    private static DefaultTableModel criarModeloNaoEditavel(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
