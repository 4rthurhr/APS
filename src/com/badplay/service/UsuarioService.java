package com.badplay.service;

import com.badplay.exception.RecursoNaoEncontradoException;
import com.badplay.exception.ValidacaoException;
import com.badplay.model.Administrador;
import com.badplay.model.Usuario;
import com.badplay.repository.BancoDeDados;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public class UsuarioService {
    private static final Pattern EMAIL_REGEX = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private final BancoDeDados db = BancoDeDados.getInstance();

    /**
     * RF01 / UC01 - Cadastrar usuário
     */
    public Usuario cadastrarUsuario(String nome, String email, String senha, LocalDate dataNascimento) {
        validarNomeEmailSenha(nome, email, senha);
        if (dataNascimento == null) {
            throw new ValidacaoException("A data de nascimento é obrigatória.");
        }
        if (dataNascimento.isAfter(LocalDate.now())) {
            throw new ValidacaoException("A data de nascimento não pode ser futura.");
        }

        String emailNorm = email.trim().toLowerCase();
        boolean existe = db.getUsuarios().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(emailNorm));
        if (existe) {
            throw new ValidacaoException("Já existe um usuário cadastrado com o e-mail: " + emailNorm);
        }

        Usuario novo = new Usuario(db.proximoIdUsuario(), nome.trim(), emailNorm, senha, dataNascimento);
        db.getUsuarios().add(novo);
        db.salvar();
        return novo;
    }

    /**
     * RF02 - Cadastrar administrador
     */
    public Administrador cadastrarAdministrador(String nome, String email, String senha) {
        validarNomeEmailSenha(nome, email, senha);

        String emailNorm = email.trim().toLowerCase();
        boolean existe = db.getAdministradores().stream()
                .anyMatch(a -> a.getEmail().equalsIgnoreCase(emailNorm));
        if (existe) {
            throw new ValidacaoException("Já existe um administrador cadastrado com o e-mail: " + emailNorm);
        }

        Administrador novo = new Administrador(db.proximoIdAdministrador(), nome.trim(), emailNorm, senha);
        db.getAdministradores().add(novo);
        db.salvar();
        return novo;
    }

    public Usuario autenticarUsuario(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            throw new ValidacaoException("Informe e-mail e senha.");
        }
        return db.getUsuarios().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email.trim()) && u.getSenha().equals(senha))
                .findFirst()
                .orElseThrow(() -> new ValidacaoException("E-mail ou senha de usuário inválidos."));
    }

    public Administrador autenticarAdministrador(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            throw new ValidacaoException("Informe e-mail e senha.");
        }
        return db.getAdministradores().stream()
                .filter(a -> a.getEmail().equalsIgnoreCase(email.trim()) && a.getSenha().equals(senha))
                .findFirst()
                .orElseThrow(() -> new ValidacaoException("E-mail ou senha de administrador inválidos."));
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return db.getUsuarios().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado (ID: " + id + ")."));
    }

    public Administrador buscarAdministradorPorId(Long id) {
        return db.getAdministradores().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Administrador não encontrado (ID: " + id + ")."));
    }

    public List<Usuario> listarUsuarios() {
        return List.copyOf(db.getUsuarios());
    }

    public List<Administrador> listarAdministradores() {
        return List.copyOf(db.getAdministradores());
    }

    private void validarNomeEmailSenha(String nome, String email, String senha) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome é obrigatório.");
        }
        if (email == null || email.isBlank() || !EMAIL_REGEX.matcher(email.trim()).matches()) {
            throw new ValidacaoException("Informe um e-mail válido.");
        }
        if (senha == null || senha.length() < 6) {
            throw new ValidacaoException("A senha deve ter no mínimo 6 caracteres.");
        }
    }
}
