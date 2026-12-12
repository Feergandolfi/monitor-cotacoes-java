package br.com.monitorcotacoes.app;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import br.com.monitorcotacoes.model.Cotacao;
import br.com.monitorcotacoes.service.AnalisadorCotacao;
import br.com.monitorcotacoes.service.ServicoCotacaoApi;

public class JanelaMonitor extends JFrame {

    private final ServicoCotacaoApi servicoApi;
    private final AnalisadorCotacao analisador;
    private final JTextField campoTicker;
    private final JButton botaoConsultar;
    private final JTextArea areaResultado;

    public JanelaMonitor() {
        super("Monitor de Cotações (Simulação Didática)");
        this.servicoApi = new ServicoCotacaoApi();
        this.analisador = new AnalisadorCotacao();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JLabel rotuloTicker = new JLabel("Ticker (ex.: PETR4, VALE3, ITUB4):");
        campoTicker = new JTextField(10);
        botaoConsultar = new JButton("Consultar");

        painelTopo.add(rotuloTicker);
        painelTopo.add(campoTicker);
        painelTopo.add(botaoConsultar);

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaResultado.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        areaResultado.setText("Introduza um ticker e clique em Consultar para obter a análise.");

        JScrollPane painelCentral = new JScrollPane(areaResultado);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        add(painelTopo, BorderLayout.NORTH);
        add(painelCentral, BorderLayout.CENTER);

        botaoConsultar.addActionListener(this::consultarCotacao);
        campoTicker.addActionListener(this::consultarCotacao);
    }

    private void consultarCotacao(ActionEvent evento) {
        String ticker = campoTicker.getText().trim();
        if (ticker.isEmpty()) {
            areaResultado.setText("Por favor, introduza um ticker válido (ex.: PETR4).");
            return;
        }

        botaoConsultar.setEnabled(false);
        areaResultado.setText("A consultar dados de " + ticker.toUpperCase() + "...");

        SwingWorker<String, Void> tarefa = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                try {
                    Cotacao cotacao = servicoApi.buscarCotacao(ticker);
                    String sinal = analisador.gerarSinal(cotacao);

                    return String.format(
                            "Ativo: %s - %s%n"
                            + "Preço Atual: R$ %.2f%n"
                            + "Preço de Referência/Média: R$ %.2f%n"
                            + "Estado: %s%n%n"
                            + "Aviso: regra matemática ilustrativa; não constitui recomendação financeira.",
                            cotacao.getTicker(),
                            cotacao.getNomeEmpresa(),
                            cotacao.getPrecoAtual(),
                            cotacao.getPrecoMedio(),
                            sinal
                    );
                } catch (Exception e) {
                    return "Erro ao consultar cotação: " + e.getMessage();
                }
            }

            @Override
            protected void done() {
                try {
                    areaResultado.setText(get());
                } catch (Exception e) {
                    areaResultado.setText("Erro inesperado ao atualizar o ecrã: " + e.getMessage());
                } finally {
                    botaoConsultar.setEnabled(true);
                }
            }
        };

        tarefa.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JanelaMonitor janela = new JanelaMonitor();
            janela.setVisible(true);
        });
    }
}