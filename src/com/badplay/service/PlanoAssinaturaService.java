package com.badplay.service;

import com.badplay.exception.RecursoNaoEncontradoException;
import com.badplay.exception.ValidacaoException;
import com.badplay.model.*;
import com.badplay.repository.BancoDeDados;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PlanoAssinaturaService {
    private final BancoDeDados db = BancoDeDados.getInstance();

    // ==================== PLANOS (RF07 / UC09) ====================

    public Plano criarPlano(TipoPlano tipo, BigDecimal valor) {
        validarPlano(tipo, valor);
        Plano plano = new Plano(db.proximoIdPlano(), tipo, valor);
        db.getPlanos().add(plano);
        db.salvar();
        return plano;
    }

    public Plano atualizarPlano(Long id, TipoPlano tipo, BigDecimal valor) {
        validarPlano(tipo, valor);
        Plano plano = buscarPlanoPorId(id);
        plano.setTipo(tipo);
        plano.setValor(valor);
        db.salvar();
        return plano;
    }

    public void excluirPlano(Long id) {
        Plano plano = buscarPlanoPorId(id);
        boolean emUso = db.getAssinaturas().stream()
                .anyMatch(a -> a.getPlano().equals(plano) && a.getStatus() == StatusAssinatura.ATIVA);
        if (emUso) {
            throw new ValidacaoException("Não é possível excluir um plano que possui assinaturas ativas.");
        }
        db.getPlanos().remove(plano);
        db.salvar();
    }

    public Plano buscarPlanoPorId(Long id) {
        return db.getPlanos().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado (ID: " + id + ")."));
    }

    public List<Plano> listarPlanos() {
        return db.getPlanos().stream()
                .sorted(Comparator.comparing(Plano::getValor))
                .collect(Collectors.toList());
    }

    private void validarPlano(TipoPlano tipo, BigDecimal valor) {
        if (tipo == null) {
            throw new ValidacaoException("O tipo do plano é obrigatório (BÁSICO, PADRÃO ou PREMIUM).");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("O valor do plano deve ser positivo.");
        }
    }

    // ==================== ASSINATURAS (RF08 / UC02 / DS01) ====================

    /**
     * RF08 / UC02 / DS01:
     * Valida os dados de pagamento, cancela qualquer assinatura ATIVA anterior do usuário,
     * cria a nova assinatura com início hoje, fim em 30 dias e status ATIVA.
     */
    public Assinatura assinarPlano(Usuario usuario, Plano plano, DadosPagamento pagamento) {
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado.");
        }
        if (plano == null) {
            throw new RecursoNaoEncontradoException("Plano não encontrado.");
        }
        validarDadosPagamento(pagamento);

        // Cancela assinatura(s) ATIVA(s) anterior(es)
        for (Assinatura a : db.getAssinaturas()) {
            if (a.getUsuario().equals(usuario) && a.getStatus() == StatusAssinatura.ATIVA) {
                a.setStatus(StatusAssinatura.CANCELADA);
            }
        }

        LocalDate hoje = LocalDate.now();
        Assinatura nova = new Assinatura(
                db.proximoIdAssinatura(),
                usuario,
                plano,
                hoje,
                hoje.plusDays(30),
                StatusAssinatura.ATIVA
        );
        db.getAssinaturas().add(nova);
        db.salvar();
        return nova;
    }

    public Optional<Assinatura> buscarAssinaturaAtiva(Usuario usuario) {
        return db.getAssinaturas().stream()
                .filter(a -> a.getUsuario().equals(usuario) && a.getStatus() == StatusAssinatura.ATIVA)
                .findFirst();
    }

    public List<Assinatura> listarAssinaturasDoUsuario(Usuario usuario) {
        return db.getAssinaturas().stream()
                .filter(a -> a.getUsuario().equals(usuario))
                .sorted(Comparator.comparing(Assinatura::getId).reversed())
                .collect(Collectors.toList());
    }

    private void validarDadosPagamento(DadosPagamento pagamento) {
        if (pagamento == null) {
            throw new ValidacaoException("Os dados de pagamento são obrigatórios.");
        }
        String cartaoLimpo = pagamento.getNumeroCartao() == null ? "" : pagamento.getNumeroCartao().replaceAll("\\D", "");
        if (cartaoLimpo.length() < 16) {
            throw new ValidacaoException("Número do cartão inválido: informe pelo menos 16 dígitos numéricos.");
        }
        if (pagamento.getNomeTitular() == null || pagamento.getNomeTitular().trim().length() < 3) {
            throw new ValidacaoException("Informe o nome completo do titular do cartão.");
        }
        String cvvLimpo = pagamento.getCvv() == null ? "" : pagamento.getCvv().replaceAll("\\D", "");
        if (cvvLimpo.length() < 3 || cvvLimpo.length() > 4) {
            throw new ValidacaoException("CVV inválido: informe 3 ou 4 dígitos numéricos.");
        }
    }
}
