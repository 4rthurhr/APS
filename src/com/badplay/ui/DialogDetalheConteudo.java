package com.badplay.ui;

import com.badplay.model.*;
import com.badplay.service.InteracaoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * T04 - Detalhe do Conteúdo (UC04 Assistir, UC05 Avaliar, UC06 Adicionar à Lista de Desejo)
 */
public class DialogDetalheConteudo extends JDialog {
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Usuario usuario;
    private final Conteudo conteudo;
    private final InteracaoService interacaoService;
    private final Runnable onAtualizado;

    private final JLabel lblMedia = TemaUI.criarLabel("");
    private final JLabel lblMinhaNota = TemaUI.criarLabel("");
    private final JComboBox<Integer> cbNota = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});

    public DialogDetalheConteudo(Frame owner, Usuario usuario, Conteudo conteudo, InteracaoService interacaoService, Runnable onAtualizado) {
        super(owner, "T04 - Detalhes: " + conteudo.getTitulo(), true);
        this.usuario = usuario;
        this.conteudo = conteudo;
        this.interacaoService = interacaoService;
        this.onAtualizado = onAtualizado;

        setSize(620, 520);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(TemaUI.FUNDO_PRINCIPAL);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Cabeçalho
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(TemaUI.FUNDO_PRINCIPAL);

        JLabel lblTitulo = TemaUI.criarTitulo(conteudo.getTitulo() + "  [" + conteudo.getTipo().getDescricao() + "]");
        JLabel lblGeneros = TemaUI.criarLabelSecundaria("Gêneros: " + conteudo.getGenerosTexto());
        JLabel lblResumo = TemaUI.criarLabelSecundaria("Informações: " + conteudo.getResumoDetalhes());

        header.add(lblTitulo);
        header.add(Box.createVerticalStrut(4));
        header.add(lblGeneros);
        header.add(Box.createVerticalStrut(2));
        header.add(lblResumo);
        root.add(header, BorderLayout.NORTH);

        // Corpo central
        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setBackground(TemaUI.FUNDO_PRINCIPAL);

        JTextArea taDesc = TemaUI.criarAreaTexto(4, 40);
        taDesc.setText(conteudo.getDescricao());
        taDesc.setEditable(false);
        JScrollPane spDesc = new JScrollPane(taDesc);
        spDesc.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Sinopse",
                0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));
        spDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        centro.add(spDesc);
        centro.add(Box.createVerticalStrut(10));

        // Se for série, exibe temporadas e episódios (composição Serie -> Temporada -> Episodio)
        if (conteudo instanceof Serie serie) {
            JTextArea taEps = TemaUI.criarAreaTexto(7, 40);
            taEps.setEditable(false);
            StringBuilder sb = new StringBuilder();
            if (serie.getTemporadas().isEmpty()) {
                sb.append("Nenhuma temporada cadastrada ainda.");
            } else {
                for (Temporada t : serie.getTemporadas()) {
                    sb.append("Temporada ").append(t.getNumeroTemporada()).append(":\n");
                    if (t.getEpisodios().isEmpty()) {
                        sb.append("   (Sem episódios)\n");
                    } else {
                        for (Episodio ep : t.getEpisodios()) {
                            sb.append("   • Ep. ").append(ep.getNumeroEpisodio())
                              .append(" - ").append(ep.getNomeEpisodio())
                              .append(" (").append(ep.getDuracao()).append(" min) | ")
                              .append(ep.getUrlEpisodio()).append("\n");
                        }
                    }
                }
            }
            taEps.setText(sb.toString());
            taEps.setCaretPosition(0);
            JScrollPane spEps = new JScrollPane(taEps);
            spEps.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(TemaUI.BORDA_SUTIL), "Temporadas e Episódios",
                    0, 0, TemaUI.FONTE_PEQUENA, TemaUI.TEXTO_SECUNDARIO));
            centro.add(spEps);
            centro.add(Box.createVerticalStrut(10));
        }

        // Card de Avaliação (UC05)
        JPanel cardAval = TemaUI.criarCard();
        cardAval.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cardAval.add(lblMedia);
        cardAval.add(new JLabel("  |  "));
        cardAval.add(lblMinhaNota);
        cardAval.add(TemaUI.criarLabel("Nota (1-5):"));
        cardAval.add(cbNota);
        JButton btnAvaliar = TemaUI.criarBotaoSecundario("Salvar Avaliação");
        btnAvaliar.addActionListener(e -> avaliar());
        cardAval.add(btnAvaliar);
        centro.add(cardAval);

        root.add(centro, BorderLayout.CENTER);

        // Rodapé de ações (UC04 Assistir / UC06 Adicionar à Lista)
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acoes.setBackground(TemaUI.FUNDO_PRINCIPAL);

        JButton btnAssistir = TemaUI.criarBotaoPrimario("▶ Assistir (Registrar Histórico)");
        JButton btnLista = TemaUI.criarBotaoSecundario("+ Adicionar à Lista de Desejo");
        JButton btnFechar = TemaUI.criarBotaoSecundario("Fechar");

        btnAssistir.addActionListener(e -> assistir());
        btnLista.addActionListener(e -> adicionarNaLista());
        btnFechar.addActionListener(e -> dispose());

        acoes.add(btnAssistir);
        acoes.add(btnLista);
        acoes.add(btnFechar);
        root.add(acoes, BorderLayout.SOUTH);

        atualizarResumoAvaliacao();
        setContentPane(root);
    }

    private void atualizarResumoAvaliacao() {
        double media = interacaoService.calcularMediaAvaliacoes(conteudo);
        lblMedia.setText(media > 0 ? String.format("Média: ★ %.1f/5", media) : "Média: sem notas");

        Optional<Avaliacao> minha = interacaoService.buscarAvaliacao(usuario, conteudo);
        if (minha.isPresent()) {
            lblMinhaNota.setText("Sua nota: " + minha.get().getNota());
            cbNota.setSelectedItem(minha.get().getNota());
        } else {
            lblMinhaNota.setText("Você ainda não avaliou");
        }
    }

    private void assistir() {
        try {
            Historico h = interacaoService.registrarVisualizacao(usuario, conteudo);
            String msg = "Visualização registrada com sucesso!\nÚltimo acesso: " + h.getTimestamp().format(FORMATO_DATA_HORA);
            if (conteudo instanceof Filme filme) {
                msg += "\nURL de exibição: " + filme.getUrlFilme();
            }
            TemaUI.mostrarSucesso(this, msg);
            if (onAtualizado != null) onAtualizado.run();
        } catch (RuntimeException ex) {
            TemaUI.mostrarErro(this, ex.getMessage());
        }
    }

    private void avaliar() {
        try {
            Integer nota = (Integer) cbNota.getSelectedItem();
            interacaoService.avaliarConteudo(usuario, conteudo, nota != null ? nota : 0);
            atualizarResumoAvaliacao();
            TemaUI.mostrarSucesso(this, "Avaliação salva com sucesso!");
            if (onAtualizado != null) onAtualizado.run();
        } catch (RuntimeException ex) {
            TemaUI.mostrarErro(this, ex.getMessage());
        }
    }

    private void adicionarNaLista() {
        List<ListaDesejo> listas = interacaoService.listarListasDoUsuario(usuario);
        if (listas.isEmpty()) {
            TemaUI.mostrarErro(this, "Você ainda não possui nenhuma lista de desejo. Crie uma na aba 'Minhas Listas'.");
            return;
        }
        ListaDesejo selecionada = (ListaDesejo) JOptionPane.showInputDialog(
                this,
                "Escolha a lista de desejo:",
                "Adicionar à Lista",
                JOptionPane.PLAIN_MESSAGE,
                null,
                listas.toArray(),
                listas.get(0)
        );
        if (selecionada != null) {
            try {
                interacaoService.adicionarConteudoNaLista(selecionada.getId(), conteudo);
                TemaUI.mostrarSucesso(this, "\"" + conteudo.getTitulo() + "\" adicionado à lista \"" + selecionada.getNome() + "\"!");
                if (onAtualizado != null) onAtualizado.run();
            } catch (RuntimeException ex) {
                TemaUI.mostrarErro(this, ex.getMessage());
            }
        }
    }
}
