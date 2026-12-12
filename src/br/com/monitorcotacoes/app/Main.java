package br.com.monitorcotacoes.app;

import java.util.Scanner;

import br.com.monitorcotacoes.model.Cotacao;
import br.com.monitorcotacoes.service.AnalisadorCotacao;
import br.com.monitorcotacoes.service.ServicoCotacaoApi;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ServicoCotacaoApi servicoApi = new ServicoCotacaoApi();
        AnalisadorCotacao analisador = new AnalisadorCotacao();

        System.out.println("=== MONITOR DE COTACOES (SIMULACAO DIDATICA) ===");
        System.out.print("Digite o ticker da acao (ex.: PETR4, VALE3, ITUB4): ");
        String ticker = scanner.nextLine();

        try {
            // [BACKEND] 1. Busca os dados na API externa e monta o objeto Cotacao
            Cotacao cotacao = servicoApi.buscarCotacao(ticker);

            // [BACKEND] 2. Aplica a regra de negocio sobre a cotacao
            String sinal = analisador.gerarSinal(cotacao);

            // [FRONTEND - Console] 3. Exibe o resultado formatado na tela
            System.out.println("\n--- Resultado da Analise ---");
            System.out.println("Ativo: " + cotacao.getTicker() + " - " + cotacao.getNomeEmpresa());
            System.out.printf("Preco Atual: R$ %.2f%n", cotacao.getPrecoAtual());
            System.out.printf("Preco de Referencia/Media: R$ %.2f%n", cotacao.getPrecoMedio());
            System.out.println("Status: " + sinal);
            System.out.println("Aviso: regra matematica ilustrativa; nao e recomendacao financeira.");
        } catch (Exception e) {
            System.out.println("\nErro ao consultar cotacao: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}