package com.badplay.ui;

import com.badplay.model.Usuario;
import com.badplay.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * T01 - Cadastro de Usuário (RF01 / UC01)
 */
public class TelaCadastroUsuario extends JDialog {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final UsuarioService usuarioService = new UsuarioService();

    private final JTextField tfNome = TemaUI.criarCampoTexto(24);
    private final JTextField tfEmail = TemaUI.criarCampoTexto(24);
    private final JPasswordField pfSenha = TemaUI.criarCampoSenha(24);
    private final JTextField tfDataNasc = TemaUI.criarCampoTexto(24);
    private Usuario usuarioCadastrado;

    public TelaCadastroUsuario(Frame owner) {
        super(owner, "T01 - Cadastro de Usuário (UC01)", true);
        setSize(420, 380);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(TemaUI.FUNDO_PRINCIPAL);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titulo = TemaUI.criarTitulo("Criar conta no BadPlay");
        root.add(titulo, BorderLayout.NORTH);

        JPanel form = TemaUI.criarCard();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(TemaUI.criarLabel("Nome completo:"), gbc);
        gbc.gridy = 1;
        form.add(tfNome, gbc);

        gbc.gridy = 2;
        form.add(TemaUI.criarLabel("E-mail (único):"), gbc);
        gbc.gridy = 3;
        form.add(tfEmail, gbc);

        gbc.gridy = 4;
        form.add(TemaUI.criarLabel("Senha (mínimo 6 caracteres):"), gbc);
        gbc.gridy = 5;
        form.add(pfSenha, gbc);

        gbc.gridy = 6;
        form.add(TemaUI.criarLabel("Data de nascimento (dd/MM/yyyy):"), gbc);
        gbc.gridy = 7;
        tfDataNasc.setToolTipText("Exemplo: 15/08/2001");
        form.add(tfDataNasc, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setBackground(TemaUI.FUNDO_PRINCIPAL);
        JButton btnCancelar = TemaUI.criarBotaoSecundario("Cancelar");
        JButton btnSalvar = TemaUI.criarBotaoPrimario("Cadastrar");
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);
        root.add(botoes, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvar());

        setContentPane(root);
    }

    private void salvar() {
        try {
            LocalDate dataNascimento = null;
            String textoData = tfDataNasc.getText().trim();
            if (!textoData.isEmpty()) {
                try {
                    dataNascimento = LocalDate.parse(textoData, FORMATO_DATA);
                } catch (DateTimeParseException ex) {
                    TemaUI.mostrarErro(this, "Data de nascimento inválida. Use o formato dd/MM/yyyy (ex: 15/08/2001).");
                    return;
                }
            }
            usuarioCadastrado = usuarioService.cadastrarUsuario(
                    tfNome.getText(),
                    tfEmail.getText(),
                    new String(pfSenha.getPassword()),
                    dataNascimento
            );
            TemaUI.mostrarSucesso(this, "Usuário \"" + usuarioCadastrado.getNome() + "\" cadastrado com sucesso!");
            dispose();
        } catch (RuntimeException ex) {
            TemaUI.mostrarErro(this, ex.getMessage());
        }
    }

    public Usuario getUsuarioCadastrado() {
        return usuarioCadastrado;
    }
}
