package br.com.monitorcotacoes.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import br.com.monitorcotacoes.model.Cotacao;

public class ServicoCotacaoApi {

    private static final String BASE_URL = "https://brapi.dev/api/quote/";
    private final HttpClient httpClient;

    public ServicoCotacaoApi() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public Cotacao buscarCotacao(String ticker) throws Exception {
        String tickerLimpo = ticker.trim().toUpperCase();
        String url = BASE_URL + tickerLimpo;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Falha ao consultar API (HTTP " + response.statusCode() + "). Verifique o ticker ou token/limite.");
        }

        String json = response.body();

        String nomeEmpresa = extrairTexto(json, "\"shortName\":\"", "\"");
        if (nomeEmpresa.isEmpty()) {
            nomeEmpresa = extrairTexto(json, "\"longName\":\"", "\"");
        }
        if (nomeEmpresa.isEmpty()) {
            nomeEmpresa = tickerLimpo;
        }

        double precoAtual = extrairNumero(json, "\"regularMarketPrice\":");
        // Como a API grátis simples nem sempre traz média de vários dias no endpoint básico,
        // usamos uma média de referência baseada na variação/abertura ou calculada quando disponível
        double abertura = extrairNumero(json, "\"regularMarketOpen\":");
        double precoMedioReferencia = abertura > 0 ? abertura : precoAtual;

        if (precoAtual <= 0) {
            throw new RuntimeException("Nao foi possivel ler o preco atual para o ticker " + tickerLimpo);
        }

        return new Cotacao(tickerLimpo, nomeEmpresa, precoAtual, precoMedioReferencia);
    }

    private String extrairTexto(String fonte, String prefixo, String sufixo) {
        int inicio = fonte.indexOf(prefixo);
        if (inicio == -1) {
            return "";
        }
        inicio += prefixo.length();
        int fim = fonte.indexOf(sufixo, inicio);
        if (fim == -1) {
            return "";
        }
        return fonte.substring(inicio, fim);
    }

    private double extrairNumero(String fonte, String chave) {
        int inicio = fonte.indexOf(chave);
        if (inicio == -1) {
            return -1.0;
        }
        inicio += chave.length();
        StringBuilder numero = new StringBuilder();
        while (inicio < fonte.length()) {
            char c = fonte.charAt(inicio);
            if (Character.isDigit(c) || c == '.' || c == '-') {
                numero.append(c);
            } else if (numero.length() > 0) {
                break;
            }
            inicio++;
        }
        try {
            return Double.parseDouble(numero.toString());
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}