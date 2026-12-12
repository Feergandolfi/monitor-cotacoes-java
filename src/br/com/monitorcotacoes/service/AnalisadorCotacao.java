package br.com.monitorcotacoes.service;

import br.com.monitorcotacoes.model.Cotacao;

public class AnalisadorCotacao {

    public String gerarSinal(Cotacao cotacao) {
        double atual = cotacao.getPrecoAtual();
        double media = cotacao.getPrecoMedio();

        if (media <= 0) {
            return "SEM DADOS SUFICIENTES (media indisponivel)";
        }

        double diferencaPercentual = ((atual - media) / media) * 100.0;

        if (diferencaPercentual <= -5.0) {
            return String.format("SUGESTAO DE COMPRA (%.2f%% abaixo da media)", diferencaPercentual);
        } else if (diferencaPercentual >= 5.0) {
            return String.format("SUGESTAO DE VENDA (%.2f%% acima da media)", diferencaPercentual);
        } else {
            return String.format("NEUTRO / AGUARDAR (variacao de %.2f%% em relacao a media)", diferencaPercentual);
        }
    }
}