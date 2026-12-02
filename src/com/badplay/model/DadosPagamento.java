package com.badplay.model;

public class DadosPagamento {
    private final String numeroCartao;
    private final String nomeTitular;
    private final String cvv;

    public DadosPagamento(String numeroCartao, String nomeTitular, String cvv) {
        this.numeroCartao = numeroCartao;
        this.nomeTitular = nomeTitular;
        this.cvv = cvv;
    }

    public String getNumeroCartao() {
        return numeroCartao;
    }

    public String getNomeTitular() {
        return nomeTitular;
    }

    public String getCvv() {
        return cvv;
    }
}
