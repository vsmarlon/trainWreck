import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class SimuladorTeste {
    public static void main(String[] args) throws IOException {
        testarSorteioDeEstacoes();
        testarConstrucaoDaLinha();
        testarAgendaDePartidas();
        testarMovimentoDePassageirosNaEstacao();
        testarExecucaoCompletaGeraRelatorio();
        System.out.println("Todos os testes passaram.");
    }

    private static void testarSorteioDeEstacoes() {
        Random random = new Random(1234L);
        for (int i = 0; i < 200; i++) {
            int numeroEstacoes = Simulador.sortearNumeroEstacoes(random);
            assert numeroEstacoes >= 10 && numeroEstacoes <= 30 : "Numero de estacoes fora do intervalo.";
        }
    }

    private static void testarConstrucaoDaLinha() {
        LinhaFerroviaria linha = LinhaFerroviaria.construir(10);
        assert linha.getNumeroEstacoes() == 10 : "Quantidade de estacoes incorreta.";
        assert linha.getTotalKm() == 220 : "Total de km incorreto para 10 estacoes.";
        assert linha.getPontoA().getIndiceKm() == 0 : "Ponto A em posicao incorreta.";
        assert linha.getPontoB().getIndiceKm() == 220 : "Ponto B em posicao incorreta.";
        assert linha.getDesvios().size() == 20 : "Cada estacao deveria possuir dois desvios laterais.";

        for (Trecho trecho : linha.getTrechos()) {
            int nosNoTrecho = 0;
            for (NoTrilho no : linha.getNos()) {
                if (no.getTrecho() == trecho && !no.ehParada() && !no.ehDesvio()) {
                    nosNoTrecho++;
                }
            }
            assert nosNoTrecho == 20 : "Cada trecho deveria ter exatamente 20 nos de trilho.";
        }

        for (int i = 1; i <= 10; i++) {
            Estacao estacaoModelo = linha.getEstacoes().get(i - 1);
            NoTrilho estacao = estacaoModelo.getNo();
            assert estacao.ehEstacao() : "Estacao ausente no encadeamento principal.";
            assert estacaoModelo.getDesvioLadoA() != null : "Desvio do lado A ausente.";
            assert estacaoModelo.getDesvioLadoB() != null : "Desvio do lado B ausente.";
            assert estacaoModelo.getDesvioLadoA().getAnterior() == estacao.getAnterior()
                : "Desvio do lado A deveria sair do no imediatamente antes da estacao.";
            assert estacaoModelo.getDesvioLadoA().getProximo() == estacao
                : "Desvio do lado A deveria retornar para a estacao.";
            assert estacaoModelo.getDesvioLadoB().getAnterior() == estacao
                : "Desvio do lado B deveria retornar para a estacao.";
            assert estacaoModelo.getDesvioLadoB().getProximo() == estacao.getProximo()
                : "Desvio do lado B deveria sair para o no imediatamente apos a estacao.";
        }
    }

    private static void testarAgendaDePartidas() {
        Simulador simulador = new Simulador(new Random(1L), 10);
        assert simulador.getAgenda().size() == 40 : "A agenda deveria conter 40 partidas.";
        assert simulador.getAgenda().get(0).getHorarioPlanejado() == 8 * 60 : "Primeira partida incorreta.";
        assert simulador.getAgenda().get(simulador.getAgenda().size() - 1).getHorarioPlanejado() == 17 * 60 + 30
            : "Ultima partida incorreta.";
        assert simulador.getAgenda().get(0).getDirecao() == Direcao.A_PARA_B : "A primeira partida deveria sair de A.";
        assert simulador.getAgenda().get(1).getDirecao() == Direcao.B_PARA_A : "A segunda partida deveria sair de B.";
        assert simulador.getAgenda().get(2).getHorarioPlanejado() == 8 * 60 + 30 : "As partidas deveriam repetir a cada 30 minutos.";
    }

    private static void testarMovimentoDePassageirosNaEstacao() {
        Simulador simulador = new Simulador(new Random(99L), 10);
        for (int passageiros = 0; passageiros <= 50; passageiros++) {
            for (int i = 0; i < 50; i++) {
                MovimentoEstacao movimento = simulador.sortearMovimentoNaEstacao(passageiros);
                assert movimento.desceram() >= 0 && movimento.desceram() <= Math.min(10, passageiros)
                    : "Quantidade de descidas fora do limite.";
                assert movimento.subiram() >= 0 && movimento.subiram() <= 10
                    : "Quantidade de subidas fora do limite.";
                assert movimento.totalPessoas() % 2 == 0 : "Soma de subidas e descidas deveria ser par.";
                assert movimento.duracaoMinutos() >= 1 : "Duracao minima de parada deve ser 1.";
            }
        }
    }

    private static void testarExecucaoCompletaGeraRelatorio() throws IOException {
        Simulador simulador = new Simulador(new Random(7L), 10);
        simulador.executarAteOFimSemPausa();

        Path relatorio = Path.of("saida", "relatorio_estacoes.txt");
        assert simulador.getQuantidadeTrensFinalizados() == simulador.getAgenda().size()
            : "Todos os trens agendados deveriam concluir a simulacao.";
        assert Files.exists(relatorio) : "O relatorio final nao foi criado.";
        String conteudo = Files.readString(relatorio);
        assert conteudo.contains("RELATORIO FINAL DA SIMULACAO DE TREM") : "Cabecalho do relatorio ausente.";
        assert conteudo.contains("Estacao 1") : "Relatorio nao lista as estacoes.";
    }
}
