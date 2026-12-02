package com.badplay.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Paleta de cores e utilitários visuais para manter consistência em toda a interface Swing do BadPlay.
 */
public final class TemaUI {
    public static final Color FUNDO_PRINCIPAL = new Color(20, 20, 24);
    public static final Color FUNDO_CARD = new Color(32, 32, 38);
    public static final Color FUNDO_CAMPO = new Color(45, 45, 54);
    public static final Color VERMELHO_DESTAQUE = new Color(229, 9, 20);
    public static final Color VERMELHO_HOVER = new Color(195, 8, 18);
    public static final Color CINZA_BOTAO = new Color(68, 68, 78);
    public static final Color TEXTO_CLARO = new Color(245, 245, 245);
    public static final Color TEXTO_SECUNDARIO = new Color(175, 175, 185);
    public static final Color VERDE_SUCESSO = new Color(46, 160, 67);
    public static final Color BORDA_SUTIL = new Color(60, 60, 72);

    public static final Font FONTE_LOGO = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    private TemaUI() {
    }

    public static void aplicarTemaGlobal() {
        UIManager.put("Panel.background", FUNDO_PRINCIPAL);
        UIManager.put("OptionPane.background", FUNDO_CARD);
        UIManager.put("OptionPane.messageForeground", TEXTO_CLARO);
        UIManager.put("Label.foreground", TEXTO_CLARO);
        UIManager.put("TabbedPane.background", FUNDO_CARD);
        UIManager.put("TabbedPane.foreground", TEXTO_CLARO);
        UIManager.put("TabbedPane.selected", VERMELHO_DESTAQUE);
        UIManager.put("ComboBox.background", FUNDO_CAMPO);
        UIManager.put("ComboBox.foreground", TEXTO_CLARO);
        UIManager.put("List.background", FUNDO_CAMPO);
        UIManager.put("List.foreground", TEXTO_CLARO);
        UIManager.put("List.selectionBackground", VERMELHO_DESTAQUE);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ScrollPane.background", FUNDO_PRINCIPAL);
        UIManager.put("Viewport.background", FUNDO_CARD);
    }

    public static JButton criarBotaoPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(VERMELHO_DESTAQUE);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONTE_SUBTITULO);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    public static JButton criarBotaoSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(CINZA_BOTAO);
        btn.setForeground(TEXTO_CLARO);
        btn.setFont(FONTE_NORMAL);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    public static JTextField criarCampoTexto(int colunas) {
        JTextField tf = new JTextField(colunas);
        estilizarCampoTexto(tf);
        return tf;
    }

    public static JPasswordField criarCampoSenha(int colunas) {
        JPasswordField pf = new JPasswordField(colunas);
        estilizarCampoTexto(pf);
        return pf;
    }

    public static void estilizarCampoTexto(JTextField tf) {
        tf.setBackground(FUNDO_CAMPO);
        tf.setForeground(TEXTO_CLARO);
        tf.setCaretColor(TEXTO_CLARO);
        tf.setFont(FONTE_NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_SUTIL, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
    }

    public static JTextArea criarAreaTexto(int linhas, int colunas) {
        JTextArea ta = new JTextArea(linhas, colunas);
        ta.setBackground(FUNDO_CAMPO);
        ta.setForeground(TEXTO_CLARO);
        ta.setCaretColor(TEXTO_CLARO);
        ta.setFont(FONTE_NORMAL);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 8, 6, 8));
        return ta;
    }

    public static JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(TEXTO_CLARO);
        lbl.setFont(FONTE_NORMAL);
        return lbl;
    }

    public static JLabel criarLabelSecundaria(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(TEXTO_SECUNDARIO);
        lbl.setFont(FONTE_PEQUENA);
        return lbl;
    }

    public static JLabel criarTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(TEXTO_CLARO);
        lbl.setFont(FONTE_TITULO);
        return lbl;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setBackground(FUNDO_CARD);
        tabela.setForeground(TEXTO_CLARO);
        tabela.setGridColor(BORDA_SUTIL);
        tabela.setRowHeight(28);
        tabela.setFont(FONTE_NORMAL);
        tabela.setSelectionBackground(VERMELHO_DESTAQUE);
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);

        JTableHeader header = tabela.getTableHeader();
        header.setBackground(FUNDO_CAMPO);
        header.setForeground(TEXTO_CLARO);
        header.setFont(FONTE_SUBTITULO);
        header.setReorderingAllowed(false);
    }

    public static JPanel criarCard() {
        JPanel panel = new JPanel();
        panel.setBackground(FUNDO_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_SUTIL, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }

    public static void mostrarErro(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Atenção - BadPlay", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarSucesso(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "BadPlay", JOptionPane.INFORMATION_MESSAGE);
    }
}
