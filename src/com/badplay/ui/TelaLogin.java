package com.badplay.ui;

import com.badplay.model.Administrador;
import com.badplay.model.Usuario;
import com.badplay.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Tela inicial de acesso ao sistema BadPlay (Usuário ou Administrador).
 */
public class TelaLogin extends JFrame {
    private final UsuarioService usuarioService = new UsuarioService();

    private final JComboBox<String> cbPerfil = new JComboBox<>(new String[]{"Usuário", "Administrador"});
    private final JTextField tfEmail = TemaUI.criarCampoTexto(24);
    private final JPasswordField pfSenha = TemaUI.criarCampoSenha(24);

    public TelaLogin() {
        super("BadPlay - Plataforma de Streaming");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 440);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaUI.FUNDO_PRINCIPAL);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Cabeçalho
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(TemaUI.FUNDO_PRINCIPAL);

        JLabel lblLogo = new JLabel("BADPLAY");
        lblLogo.setFont(TemaUI.FONTE_LOGO);
        lblLogo.setForeground(TemaUI.VERMELHO_DESTAQUE);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = TemaUI.criarLabelSecundaria("Plataforma Desktop de Streaming de Filmes e Séries");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(lblLogo);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        header.add(Box.createVerticalStrut(18));

        // Card de login
        JPanel card = TemaUI.criarCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        card.add(TemaUI.criarLabel("Entrar como:"), gbc);
        gbc.gridy = 1;
        cbPerfil.setFont(TemaUI.FONTE_NORMAL);
        card.add(cbPerfil, gbc);

        gbc.gridy = 2;
        card.add(TemaUI.criarLabel("E-mail:"), gbc);
        gbc.gridy = 3;
        tfEmail.setText("usuario@badplay.com");
        card.add(tfEmail, gbc);

        gbc.gridy = 4;
        card.add(TemaUI.criarLabel("Senha:"), gbc);
        gbc.gridy = 5;
        pfSenha.setText("123456");
        card.add(pfSenha, gbc);

        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setBackground(TemaUI.FUNDO_CARD);
        JButton btnEntrar = TemaUI.criarBotaoPrimario("Entrar");
        JButton btnCadastrar = TemaUI.criarBotaoSecundario("Criar Conta (T01)");
        botoes.add(btnEntrar);
        botoes.add(btnCadastrar);

        gbc.gridy = 6;
        gbc.insets = new Insets(14, 4, 4, 4);
        card.add(botoes, gbc);

        // Rodapé com contas de demonstração
        JLabel lblDica = TemaUI.criarLabelSecundaria(
                "<html><center>Contas prontas para teste:<br>" +
                "Usuário: <b>usuario@badplay.com</b> / <b>123456</b><br>" +
                "Admin: <b>admin@badplay.com</b> / <b>123456</b></center></html>"
        );
        lblDica.setHorizontalAlignment(SwingConstants.CENTER);
        lblDica.setBorder(new EmptyBorder(12, 0, 0, 0));

        // Atualiza e-mail de demonstração ao alternar o perfil
        cbPerfil.addActionListener(e -> {
            if (cbPerfil.getSelectedIndex() == 0) {
                tfEmail.setText("usuario@badplay.com");
            } else {
                tfEmail.setText("admin@badplay.com");
            }
            pfSenha.setText("123456");
        });

        btnEntrar.addActionListener(e -> realizarLogin());
        btnCadastrar.addActionListener(e -> abrirCadastro());
        getRootPane().setDefaultButton(btnEntrar);

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(lblDica, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void realizarLogin() {
        String email = tfEmail.getText();
        String senha = new String(pfSenha.getPassword());
        try {
            if (cbPerfil.getSelectedIndex() == 0) {
                Usuario usuario = usuarioService.autenticarUsuario(email, senha);
                new TelaPrincipalUsuario(usuario).setVisible(true);
            } else {
                Administrador admin = usuarioService.autenticarAdministrador(email, senha);
                new TelaPrincipalAdmin(admin).setVisible(true);
            }
            dispose();
        } catch (RuntimeException ex) {
            TemaUI.mostrarErro(this, ex.getMessage());
        }
    }

    private void abrirCadastro() {
        TelaCadastroUsuario dialog = new TelaCadastroUsuario(this);
        dialog.setVisible(true);
        if (dialog.getUsuarioCadastrado() != null) {
            cbPerfil.setSelectedIndex(0);
            tfEmail.setText(dialog.getUsuarioCadastrado().getEmail());
            pfSenha.setText("");
            pfSenha.requestFocus();
        }
    }
}
