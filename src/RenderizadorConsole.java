import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RenderizadorConsole {
    public void imprimirCabecalhoInicial(Simulador simulador) {
        System.out.println("============================================================");
        System.out.println("SIMULADOR DE TREM");
        System.out.println("============================================================");
        System.out.println("Estacoes sorteadas: " + simulador.getLinha().getNumeroEstacoes());
        System.out.println("Horario de partidas: 08:00 ate 17:30, de 30 em 30 minutos.");
        System.out.println("Cada tecla avanca a simulacao em 1 minuto.");
        System.out.println("Relatorio final: saida/relatorio_estacoes.txt");
        System.out.println("============================================================");
    }

    public void imprimirEstado(int minutoProcessado, Simulador simulador, List<String> eventos) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("MINUTO " + TempoUtil.formatarMinutoDoDia(minutoProcessado));
        System.out.println("============================================================");

        if (eventos.isEmpty()) {
            System.out.println("Eventos do minuto:");
            System.out.println("- Nenhum evento relevante neste minuto.");
        } else {
            System.out.println("Eventos do minuto:");
            for (String evento : eventos) {
                System.out.println("- " + evento);
            }
        }

        System.out.println();
        System.out.println("Mapa resumido:");
        System.out.println(renderizarMapa(simulador.getLinha(), simulador.getTrensAtivos()));

        System.out.println();
        System.out.println("Trens ativos:");
        List<Trem> trensOrdenados = new ArrayList<>(simulador.getTrensAtivos());
        trensOrdenados.sort(Comparator.comparingInt(Trem::getId));
        if (trensOrdenados.isEmpty()) {
            System.out.println("- Nenhum trem ativo na linha.");
        } else {
            for (Trem trem : trensOrdenados) {
                System.out.println("- " + resumirTrem(simulador.getLinha(), trem));
            }
        }
    }

    public void imprimirEncerramento(Simulador simulador) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("SIMULACAO ENCERRADA");
        System.out.println("============================================================");
        System.out.println("Horario final processado: " + TempoUtil.formatarMinutoDoDia(simulador.getUltimoMinutoProcessado()));
        System.out.println("Trens concluidos: " + simulador.getQuantidadeTrensFinalizados());
        System.out.println("Relatorio gerado em: saida/relatorio_estacoes.txt");
    }

    private String renderizarMapa(LinhaFerroviaria linha, List<Trem> trensAtivos) {
        int quantidadeParadas = linha.getNumeroEstacoes() + 2;
        List<StringBuilder> marcadoresParada = new ArrayList<>();
        List<StringBuilder> marcadoresTrecho = new ArrayList<>();

        for (int i = 0; i < quantidadeParadas; i++) {
            marcadoresParada.add(new StringBuilder());
        }

        for (int i = 0; i < quantidadeParadas - 1; i++) {
            marcadoresTrecho.add(new StringBuilder());
        }

        for (Trem trem : trensAtivos) {
            String token = trem.getCodigo() + trem.getDirecao().getSimbolo();
            NoTrilho no = trem.getNoAtual();
            if (no.ehParada()) {
                int indice = linha.indiceDaParada(no);
                anexarMarcador(marcadoresParada.get(indice), token);
            } else {
                int indiceTrecho = no.getTrecho().getId() - 1;
                String prefixo = no.ehDesvio() ? "!" : "";
                anexarMarcador(marcadoresTrecho.get(indiceTrecho), prefixo + token);
            }
        }

        StringBuilder mapa = new StringBuilder();
        for (int i = 0; i < quantidadeParadas; i++) {
            mapa.append(linha.rotuloParada(i));
            if (!marcadoresParada.get(i).isEmpty()) {
                mapa.append("{").append(marcadoresParada.get(i)).append("}");
            }

            if (i < quantidadeParadas - 1) {
                mapa.append("--");
                mapa.append("{");
                if (marcadoresTrecho.get(i).isEmpty()) {
                    mapa.append(" ");
                } else {
                    mapa.append(marcadoresTrecho.get(i));
                }
                mapa.append("}");
                mapa.append("--");
            }
        }
        return mapa.toString();
    }

    private void anexarMarcador(StringBuilder destino, String token) {
        if (!destino.isEmpty()) {
            destino.append(",");
        }
        destino.append(token);
    }

    private String resumirTrem(LinhaFerroviaria linha, Trem trem) {
        StringBuilder resumo = new StringBuilder();
        resumo.append(trem.getCodigo())
            .append(" | ")
            .append(trem.getDirecao().getDescricao())
            .append(" | ")
            .append(trem.getEstado())
            .append(" | passageiros: ")
            .append(trem.getPassageiros())
            .append(" | km ")
            .append(trem.getNoAtual().getIndiceKm())
            .append(" | ")
            .append(linha.descreverPosicao(trem.getNoAtual()));

        if (trem.getEstado() == EstadoTrem.PARADO_ESTACAO) {
            resumo.append(" | parada restante: ").append(trem.getMinutosRestantesParado()).append(" min");
        }

        if (!trem.getUltimoMotivoEspera().isBlank()) {
            resumo.append(" | espera: ").append(trem.getUltimoMotivoEspera());
        }

        return resumo.toString();
    }
}
