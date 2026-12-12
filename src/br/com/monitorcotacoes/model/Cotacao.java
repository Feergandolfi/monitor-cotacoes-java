package br.com.monitorcotacoes.model;

public class Cotacao {
    private String ticker;
    private String nomeEmpresa;
    private double precoAtual;
    private double precoMedio;

    public Cotacao(String ticker, String nomeEmpresa, double precoAtual, double precoMedio) {
        this.ticker = ticker;
        this.nomeEmpresa = nomeEmpresa;
        this.precoAtual = precoAtual;
        this.precoMedio = precoMedio;
    }

    public String getTicker() {
        return ticker;
    }

    public String getNomeEmpresa() {
        return nomeEmpresa;
    }

    public double getPrecoAtual() {
        return precoAtual;
    }

    public double getPrecoMedio() {
        return precoMedio;
    }
}