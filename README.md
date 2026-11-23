# trainWreck

Simulador ferroviário em Java que acompanha, minuto a minuto, a circulação entre os terminais A e B. O projeto usa uma lista duplamente encadeada para representar a via e uma fila em cada terminal para organizar as partidas. Assim, é possível observar por que um trem pode estar pronto para partir e ainda precisar esperar.

## Como executar

Use um JDK 17 ou superior. Na raiz do repositório, compile os arquivos de `src/` e inicie o console.

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Pressione Enter para avançar um minuto. O console mostra o estado da linha e os eventos daquele passo. Como a execução interativa usa um novo gerador de números aleatórios, a quantidade de estações e o movimento de passageiros podem variar entre viagens.

## Arquitetura

```mermaid
flowchart TD
    Main --> Simulador
    Simulador -->|consulta horários| AgendamentoPartida
    Simulador -->|controla posição e estado| Trem
    Simulador -->|consulta a via| LinhaFerroviaria
    LinhaFerroviaria --> NoTrilho
    LinhaFerroviaria --> Trecho
    LinhaFerroviaria --> Estacao
    Trem -->|posição atual| NoTrilho
    Simulador -->|exibe cada passo| RenderizadorConsole
    Simulador -->|grava totais finais| GeradorRelatorio
```

| Componente | Responsabilidade |
|---|---|
| [Main](src/Main.java) | Cria o simulador e inicia a execução interativa. |
| [Simulador](src/Simulador.java) | Mantém o relógio, a agenda, as filas e as coleções de trens ativos e finalizados. Decide quais movimentos podem ocorrer em cada minuto. |
| [LinhaFerroviaria](src/LinhaFerroviaria.java) | Constrói os terminais, os trechos, as estações e seus desvios. |
| [NoTrilho](src/NoTrilho.java) e [Trecho](src/Trecho.java) | Representam a posição individual, suas ligações e os segmentos da via. O nó registra qual trem o ocupa. |
| [Trem](src/Trem.java) e [Estacao](src/Estacao.java) | O trem mantém direção, posição, estado e passageiros a bordo. A estação acumula embarques e desembarques. |
| [RenderizadorConsole](src/RenderizadorConsole.java) e [GeradorRelatorio](src/GeradorRelatorio.java) | Apresentam a evolução da simulação no terminal e gravam os totais por estação. |

## Como a circulação funciona

A linha tem de 10 a 30 estações intermediárias. Na via principal, cada nó aponta para o anterior e o próximo, permitindo percorrer a mesma sequência nos dois sentidos. Cada estação possui dois desvios laterais, um em cada lado.

A agenda prevê duas partidas a cada meia hora, uma de cada terminal, das 08h00 às 17h30. São 40 trens ao todo. O horário agendado determina a entrada na fila. A ocupação da via determina quando o trem consegue partir.

O método `avancarMinuto()` processa cada passo nesta ordem:

1. Registra os trens previstos para o horário e os coloca nas filas dos respectivos terminais.
2. Tenta inserir na linha o primeiro trem de cada fila.
3. Atualiza as paradas em estação.
4. Processa os deslocamentos, registra os movimentos ou motivos de espera e avança o relógio.

Antes de ocupar uma nova posição, o simulador considera a ocupação dos nós e as regras de acesso ao trecho e à estação. Um trem pode aguardar em um desvio de chegada. Já o tempo de parada para passageiros depende do movimento na estação: se quatro pessoas embarcam e duas desembarcam, a parada dura três minutos. Com movimento zero, a parada dura um minuto.

## Encerramento e relatório

A simulação completa termina depois da última partida prevista, quando as filas estão vazias e todos os trens ativos concluíram o percurso. O programa grava o número de viagens concluídas e os totais de embarques e desembarques de cada estação em [saida/relatorio_estacoes.txt](saida/relatorio_estacoes.txt). Uma nova execução substitui o arquivo. Se a entrada do console for encerrada antes do fim, o relatório reflete o estado alcançado.

## Testes

Depois de compilar, execute a classe de testes com as asserções habilitadas:

```sh
java -ea -cp out SimuladorTeste
```

[SimuladorTeste](src/SimuladorTeste.java) verifica a construção da linha e dos desvios, os horários da agenda, os limites do movimento de passageiros e a geração do relatório após uma execução completa sem pausas. Os testes usam sementes fixas para reproduzir os cenários. Ao concluir todas as verificações, o programa imprime `Todos os testes passaram.`
