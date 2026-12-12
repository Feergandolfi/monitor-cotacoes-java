# Monitor de Cotações em Java

Aplicação didática desenvolvida em Java para consulta de cotações de ações da B3 em tempo real (via API pública `brapi.dev`), cálculo de variação percentual em relação ao preço de referência e geração de sinal ilustrativo (`COMPRA`, `VENDA` ou `NEUTRO`), disponível tanto em modo consola quanto em interface gráfica desktop (Java Swing).

## Arquitetura do Projeto

O código está estruturado em camadas segundo o princípio de Separação de Responsabilidades (*Separation of Concerns*):

- **`br.com.monitorcotacoes.model`**: Entidades de domínio (`Cotacao`), encapsulando atributos e acesso controlado via getters.
- **`br.com.monitorcotacoes.service`**: Regras de negócio e integrações externas:
  - `ServicoCotacaoApi`: Cliente HTTP nativo (`java.net.http.HttpClient`) que consulta a API `brapi.dev` e realiza o *parsing* da resposta JSON.
  - `AnalisadorCotacao`: Motor de regra percentual que compara o preço atual com o valor de referência.
- **`br.com.monitorcotacoes.app`**: Camada de apresentação, reaproveitando o mesmo núcleo de serviços em duas interfaces:
  - `Main`: Interface de linha de comando (CLI).
  - `JanelaMonitor`: Interface gráfica desktop em Java Swing com execução assíncrona (`SwingWorker`).

## Tecnologias Utilizadas

- **Java** (JDK 11+ / JavaSE-24, `java.net.http.HttpClient`, `javax.swing`)
- **API Externa**: [brapi.dev](https://brapi.dev/)
- **IDE e Versionamento**: Eclipse IDE, Git e GitHub

## Como Executar

1. Clone o repositório:
   ```bash
   git clone [https://github.com/Feergandolfi/monitor-cotacoes-java.git](https://github.com/Feergandolfi/monitor-cotacoes-java.git)