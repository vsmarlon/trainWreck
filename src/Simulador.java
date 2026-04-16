import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Simulador {
    private static final int HORARIO_INICIO = 8 * 60;
    private static final int HORARIO_FIM_PARTIDAS = 17 * 60 + 30;
    private static final int LIMITE_SEGURANCA_MINUTOS = 100_000;

    private final Random random;
    private final LinhaFerroviaria linha;
    private final List<AgendamentoPartida> agenda;
    private final List<Trem> filaAguardandoEntradaA;
    private final List<Trem> filaAguardandoEntradaB;
    private final List<Trem> trensAtivos;
    private final List<Trem> trensFinalizados;
    private final RenderizadorConsole renderizador;
    private final GeradorRelatorio geradorRelatorio;
    private int minutoAtual;
    private int ultimoMinutoProcessado;
    private int proximoIdTrem;
    private boolean relatorioGerado;

    public Simulador(Random random) {
        this(random, sortearNumeroEstacoes(random));
    }

    public Simulador(Random random, int numeroEstacoes) {
        this.random = random;
        this.linha = LinhaFerroviaria.construir(numeroEstacoes);
        this.agenda = criarAgenda();
        this.filaAguardandoEntradaA = new ArrayList<>();
        this.filaAguardandoEntradaB = new ArrayList<>();
        this.trensAtivos = new ArrayList<>();
        this.trensFinalizados = new ArrayList<>();
        this.renderizador = new RenderizadorConsole();
        this.geradorRelatorio = new GeradorRelatorio(Path.of("saida", "relatorio_estacoes.txt"));
        this.minutoAtual = HORARIO_INICIO;
        this.ultimoMinutoProcessado = HORARIO_INICIO - 1;
        this.proximoIdTrem = 1;
        this.relatorioGerado = false;
    }

    public static int sortearNumeroEstacoes(Random random) {
        return 10 + random.nextInt(21);
    }

    public LinhaFerroviaria getLinha() {
        return linha;
    }

    public List<Trem> getTrensAtivos() {
        return List.copyOf(trensAtivos);
    }

    public int getQuantidadeTrensFinalizados() {
        return trensFinalizados.size();
    }

    public int getUltimoMinutoProcessado() {
        return ultimoMinutoProcessado;
    }

    public List<AgendamentoPartida> getAgenda() {
        return List.copyOf(agenda);
    }

    public void executarInterativo() throws IOException {
        renderizador.imprimirCabecalhoInicial(this);

        while (!simulacaoEncerrada()) {
            System.out.print("Pressione qualquer tecla para avancar 1 minuto...");
            if (!aguardarProximaTecla()) {
                break;
            }
            System.out.println();

            List<String> eventos = avancarMinuto();
            renderizador.imprimirEstado(ultimoMinutoProcessado, this, eventos);
        }

        if (!relatorioGerado) {
            finalizarSimulacao();
        }
        renderizador.imprimirEncerramento(this);
    }

    public void executarAteOFimSemPausa() throws IOException {
        int minutosProcessados = 0;
        while (!simulacaoEncerrada()) {
            avancarMinuto();
            minutosProcessados++;
            if (minutosProcessados > LIMITE_SEGURANCA_MINUTOS) {
                throw new IllegalStateException(
                    "A simulacao excedeu o limite de seguranca de " + LIMITE_SEGURANCA_MINUTOS + " minutos em "
                        + TempoUtil.formatarMinutoDoDia(minutoAtual)
                        + ". Trens ativos: " + resumirTrensAtivos()
                );
            }
        }
        finalizarSimulacao();
    }

    public List<String> avancarMinuto() throws IOException {
        List<String> eventos = new ArrayList<>();
        int minutoProcessado = minutoAtual;

        registrarTrensNosHorariosProgramados(eventos);
        Set<NoTrilho> terminaisComPartidaNoMinuto = inserirTrensNaLinha(eventos);
        processarParadasEmEstacao(eventos);
        moverTrens(terminaisComPartidaNoMinuto, eventos);

        ultimoMinutoProcessado = minutoProcessado;
        minutoAtual++;

        if (simulacaoEncerrada()) {
            finalizarSimulacao();
        }

        return eventos;
    }

    private List<AgendamentoPartida> criarAgenda() {
        List<AgendamentoPartida> resultado = new ArrayList<>();
        for (int horario = HORARIO_INICIO; horario <= HORARIO_FIM_PARTIDAS; horario += 30) {
            resultado.add(new AgendamentoPartida(horario, Direcao.A_PARA_B));
            resultado.add(new AgendamentoPartida(horario, Direcao.B_PARA_A));
        }
        return resultado;
    }

    private void registrarTrensNosHorariosProgramados(List<String> eventos) {
        for (AgendamentoPartida agendamento : agenda) {
            if (agendamento.isLancado() || agendamento.getHorarioPlanejado() != minutoAtual) {
                continue;
            }

            Trem trem = new Trem(
                proximoIdTrem++,
                agendamento.getDirecao(),
                agendamento.getHorarioPlanejado(),
                agendamento.getHorarioPlanejado(),
                sortearPassageirosIniciais(),
                linha.getTerminal(agendamento.getDirecao())
            );
            filaDaDirecao(agendamento.getDirecao()).add(trem);
            agendamento.marcarLancado();

            eventos.add(
                trem.getCodigo() + " ficou pronto para sair de " + agendamento.getDirecao().getOrigem()
                    + " as " + TempoUtil.formatarMinutoDoDia(agendamento.getHorarioPlanejado())
                    + " com " + trem.getPassageiros() + " passageiros."
            );
        }
    }

    private Set<NoTrilho> inserirTrensNaLinha(List<String> eventos) {
        Set<NoTrilho> terminaisComPartidaNoMinuto = new HashSet<>();
        Direcao direcaoAutorizada = direcaoAutorizadaParaEntradasNaLinha();
        if (direcaoAutorizada == null) {
            return terminaisComPartidaNoMinuto;
        }

        List<Trem> fila = filaDaDirecao(direcaoAutorizada);
        if (fila.isEmpty()) {
            return terminaisComPartidaNoMinuto;
        }

        NoTrilho terminal = linha.getTerminal(direcaoAutorizada);
        if (terminal.getOcupante() != null || terminaisComPartidaNoMinuto.contains(terminal)) {
            Trem trem = fila.get(0);
            eventos.add(
                trem.getCodigo() + " aguardou antes de entrar na linha: "
                    + terminal.getNome() + " ainda nao esta livre."
            );
            return terminaisComPartidaNoMinuto;
        }

        Trem trem = fila.remove(0);
        trem.setNoAtual(terminal);
        terminal.setOcupante(trem);
        trensAtivos.add(trem);
        terminaisComPartidaNoMinuto.add(terminal);

        eventos.add(
            trem.getCodigo() + " entrou na linha por " + terminal.getNome()
                + " com " + trem.getPassageiros() + " passageiros."
        );

        return terminaisComPartidaNoMinuto;
    }

    private Direcao direcaoAutorizadaParaEntradasNaLinha() {
        Direcao direcaoAtiva = direcaoAtivaNaLinha();
        if (direcaoAtiva == null) {
            return proximaDirecaoNaFila();
        }

        if (existeFilaDeEntrada(direcaoOposta(direcaoAtiva))) {
            return null;
        }

        return direcaoAtiva;
    }

    private Direcao direcaoAtivaNaLinha() {
        if (trensAtivos.isEmpty()) {
            return null;
        }

        return trensAtivos.get(0).getDirecao();
    }

    private Direcao proximaDirecaoNaFila() {
        Trem primeiroA = filaAguardandoEntradaA.isEmpty() ? null : filaAguardandoEntradaA.get(0);
        Trem primeiroB = filaAguardandoEntradaB.isEmpty() ? null : filaAguardandoEntradaB.get(0);

        if (primeiroA == null) {
            return primeiroB == null ? null : Direcao.B_PARA_A;
        }

        if (primeiroB == null) {
            return Direcao.A_PARA_B;
        }

        if (primeiroA.getHorarioPlanejado() != primeiroB.getHorarioPlanejado()) {
            return primeiroA.getHorarioPlanejado() < primeiroB.getHorarioPlanejado()
                ? Direcao.A_PARA_B
                : Direcao.B_PARA_A;
        }

        return primeiroA.getId() < primeiroB.getId() ? Direcao.A_PARA_B : Direcao.B_PARA_A;
    }

    private boolean existeFilaDeEntrada(Direcao direcao) {
        return !filaDaDirecao(direcao).isEmpty();
    }

    private Direcao direcaoOposta(Direcao direcao) {
        return direcao == Direcao.A_PARA_B ? Direcao.B_PARA_A : Direcao.A_PARA_B;
    }

    private List<Trem> filaDaDirecao(Direcao direcao) {
        return direcao == Direcao.A_PARA_B ? filaAguardandoEntradaA : filaAguardandoEntradaB;
    }

    private void processarParadasEmEstacao(List<String> eventos) {
        for (Trem trem : trensAtivos) {
            if (trem.getEstado() != EstadoTrem.PARADO_ESTACAO) {
                continue;
            }

            trem.decrementarMinutoParado();
            if (trem.getMinutosRestantesParado() == 0) {
                trem.setEstado(EstadoTrem.EM_MOVIMENTO);
                trem.limparMotivoEspera();
                eventos.add(trem.getCodigo() + " concluiu a parada em " + trem.getNoAtual().getNome() + ".");
            }
        }
    }

    private void moverTrens(Set<NoTrilho> terminaisComPartidaNoMinuto, List<String> eventos) {
        List<Trem> ordem = construirOrdemDeMovimento();
        for (Trem trem : ordem) {
            if (!trensAtivos.contains(trem) || !trem.podeTentarMover()) {
                continue;
            }
            tentarMoverTrem(trem, terminaisComPartidaNoMinuto, eventos);
        }
    }

    private List<Trem> construirOrdemDeMovimento() {
        List<Trem> indoAB = trensAtivos.stream()
            .filter(Trem::podeTentarMover)
            .filter(trem -> trem.getDirecao() == Direcao.A_PARA_B)
            .sorted(Comparator.comparingInt((Trem trem) -> trem.getNoAtual().getPosicaoLinear()).reversed().thenComparingInt(Trem::getId))
            .toList();

        List<Trem> indoBA = trensAtivos.stream()
            .filter(Trem::podeTentarMover)
            .filter(trem -> trem.getDirecao() == Direcao.B_PARA_A)
            .sorted(Comparator.comparingInt((Trem trem) -> trem.getNoAtual().getPosicaoLinear()).thenComparingInt(Trem::getId))
            .toList();

        List<Trem> ordem = new ArrayList<>();
        boolean priorizaAB = (minutoAtual - HORARIO_INICIO) % 2 == 0;
        if (priorizaAB) {
            ordem.addAll(indoAB);
            ordem.addAll(indoBA);
        } else {
            ordem.addAll(indoBA);
            ordem.addAll(indoAB);
        }
        return ordem;
    }

    private void tentarMoverTrem(Trem trem, Set<NoTrilho> terminaisComPartidaNoMinuto, List<String> eventos) {
        NoTrilho atual = trem.getNoAtual();
        NoTrilho proximo = atual.vizinho(trem.getDirecao());
        if (proximo == null) {
            return;
        }

        if (proximo.ehEstacao()) {
            String motivoBloqueioEstacao = motivoBloqueioParaEntrarNaEstacao(trem, proximo);
            if (motivoBloqueioEstacao == null) {
                // Segue para a estacao normalmente.
            } else if (tentarEntrarNoDesvio(trem, proximo.getEstacao(), eventos)) {
                return;
            } else {
                registrarEspera(trem, motivoBloqueioEstacao, eventos);
                return;
            }
        }

        if (proximo.getOcupante() != null) {
            registrarEspera(trem, "proximo no ocupado por " + proximo.getOcupante().getCodigo(), eventos);
            return;
        }

        if (proximo.ehTerminal() && terminaisComPartidaNoMinuto.contains(proximo)) {
            registrarEspera(trem, "chegada ao terminal bloqueada por partida no mesmo minuto", eventos);
            return;
        }

        if (!podeEntrarNoProximoNo(trem, proximo, eventos)) {
            return;
        }

        atual.setOcupante(null);
        proximo.setOcupante(trem);
        trem.setNoAtual(proximo);
        trem.limparMotivoEspera();

        if (proximo.ehEstacao()) {
            processarChegadaEmEstacao(trem, proximo.getEstacao(), eventos);
            return;
        }

        if (proximo.ehTerminal()) {
            processarChegadaAoTerminal(trem, proximo, eventos);
            return;
        }

        if (proximo.ehDesvio()) {
            trem.setEstado(EstadoTrem.PARADO_DESVIO);
            eventos.add(trem.getCodigo() + " entrou no " + linha.descreverPosicao(proximo) + ".");
            return;
        }

        trem.setEstado(EstadoTrem.EM_MOVIMENTO);
    }

    private boolean tentarEntrarNoDesvio(Trem trem, Estacao estacao, List<String> eventos) {
        if (trem.getNoAtual().ehDesvio()) {
            return false;
        }

        NoTrilho desvio = estacao.getDesvioDeChegada(trem.getDirecao());
        if (desvio == null || desvio.getOcupante() != null) {
            return false;
        }

        NoTrilho atual = trem.getNoAtual();
        atual.setOcupante(null);
        desvio.setOcupante(trem);
        trem.setNoAtual(desvio);
        trem.setEstado(EstadoTrem.PARADO_DESVIO);
        trem.setUltimoMotivoEspera("aguardando liberacao de " + estacao.getNome());

        eventos.add(
            trem.getCodigo() + " entrou no " + linha.descreverPosicao(desvio)
                + " para aguardar liberacao de " + estacao.getNome() + "."
        );
        return true;
    }

    private String motivoBloqueioParaEntrarNaEstacao(Trem trem, NoTrilho estacao) {
        Trem tremPrioritario = tremComPrioridadeNaEstacao(estacao.getEstacao());
        if (tremPrioritario != null && tremPrioritario != trem) {
            return "estacao reservada para " + tremPrioritario.getCodigo();
        }

        NoTrilho noDeSaida = estacao.vizinho(trem.getDirecao());
        if (noDeSaida == null) {
            return null;
        }

        if (noDeSaida.getOcupante() != null) {
            return "saida de " + estacao.getNome() + " ocupada por " + noDeSaida.getOcupante().getCodigo();
        }

        Trecho trecho = noDeSaida.getTrecho();
        if (trecho != null && existeTremNoMiolo(trecho, trem)) {
            return "trecho " + trecho.getNome() + " ainda ocupado";
        }

        return null;
    }

    private boolean podeEntrarNoProximoNo(Trem trem, NoTrilho proximo, List<String> eventos) {
        if (!proximo.ehParada() && !proximo.ehDesvio()) {
            Trecho trecho = proximo.getTrecho();
            if (trecho != null && existeTremNoMiolo(trecho, trem)) {
                registrarEspera(trem, "trecho " + trecho.getNome() + " ainda ocupado", eventos);
                return false;
            }

            String motivoNaParadaDestino = motivoBloqueioAoEntrarNoTrecho(trem, trecho);
            if (motivoNaParadaDestino != null) {
                registrarEspera(trem, motivoNaParadaDestino, eventos);
                return false;
            }
        }
        return true;
    }

    private String motivoBloqueioAoEntrarNoTrecho(Trem trem, Trecho trecho) {
        if (trecho == null) {
            return null;
        }

        NoTrilho atual = trem.getNoAtual();
        if (!atual.ehParada() && !atual.ehDesvio()) {
            return null;
        }

        NoTrilho paradaDestino = trem.getDirecao() == Direcao.A_PARA_B ? trecho.getParadaDireita() : trecho.getParadaEsquerda();
        if (!paradaDestino.ehEstacao()) {
            return null;
        }

        Trem tremPrioritario = tremComPrioridadeNaEstacao(paradaDestino.getEstacao());
        if (tremPrioritario != null && tremPrioritario.getDirecao() != trem.getDirecao()) {
            return paradaDestino.getNome() + " reservada para " + tremPrioritario.getCodigo();
        }

        return null;
    }

    private boolean existeTremNoMiolo(Trecho trecho, Trem ignorar) {
        for (Trem outro : trensAtivos) {
            if (outro == ignorar || outro.getEstado() == EstadoTrem.FINALIZADO) {
                continue;
            }

            NoTrilho no = outro.getNoAtual();
            if (no == null || no.getTrecho() != trecho) {
                continue;
            }

            if (no.ehParada() || no.ehDesvio()) {
                continue;
            }

            return true;
        }
        return false;
    }

    private Trem tremComPrioridadeNaEstacao(Estacao estacao) {
        Trem ocupanteEstacao = estacao.getNo().getOcupante();
        if (ocupanteEstacao != null) {
            return ocupanteEstacao;
        }

        Trem tremLadoA = estacao.getDesvioLadoA() != null ? estacao.getDesvioLadoA().getOcupante() : null;
        Trem tremLadoB = estacao.getDesvioLadoB() != null ? estacao.getDesvioLadoB().getOcupante() : null;

        if (tremLadoA == null) {
            return tremLadoB;
        }

        if (tremLadoB == null) {
            return tremLadoA;
        }

        if (tremLadoA.getHorarioPlanejado() != tremLadoB.getHorarioPlanejado()) {
            return tremLadoA.getHorarioPlanejado() < tremLadoB.getHorarioPlanejado() ? tremLadoA : tremLadoB;
        }

        return tremLadoA.getId() < tremLadoB.getId() ? tremLadoA : tremLadoB;
    }

    private void processarChegadaEmEstacao(Trem trem, Estacao estacao, List<String> eventos) {
        MovimentoEstacao movimento = sortearMovimentoNaEstacao(trem.getPassageiros());
        estacao.registrarMovimento(movimento.subiram(), movimento.desceram());
        trem.setPassageiros(trem.getPassageiros() - movimento.desceram() + movimento.subiram());
        trem.setEstado(EstadoTrem.PARADO_ESTACAO);
        trem.setMinutosRestantesParado(movimento.duracaoMinutos());

        eventos.add(
            trem.getCodigo() + " chegou a " + estacao.getNome()
                + ": desceram " + movimento.desceram()
                + ", subiram " + movimento.subiram()
                + ", desembarque antes do embarque, parada de " + movimento.duracaoMinutos() + " min."
        );
    }

    private void processarChegadaAoTerminal(Trem trem, NoTrilho terminal, List<String> eventos) {
        terminal.setOcupante(null);
        trem.setEstado(EstadoTrem.FINALIZADO);
        trensAtivos.remove(trem);
        trensFinalizados.add(trem);

        eventos.add(
            trem.getCodigo() + " concluiu o trajeto em "
                + terminal.getNome() + " com " + trem.getPassageiros() + " passageiros."
        );
    }

    private void registrarEspera(Trem trem, String motivo, List<String> eventos) {
        trem.setUltimoMotivoEspera(motivo);
        if (trem.getNoAtual().ehDesvio()) {
            trem.setEstado(EstadoTrem.PARADO_DESVIO);
        }
        eventos.add(trem.getCodigo() + " aguardou em " + linha.descreverPosicao(trem.getNoAtual()) + ": " + motivo + ".");
    }

    public MovimentoEstacao sortearMovimentoNaEstacao(int passageirosAtuais) {
        int desceram;
        int subiram;
        int maximoDescida = Math.min(10, passageirosAtuais);

        do {
            desceram = random.nextInt(maximoDescida + 1);
            subiram = random.nextInt(11);
        } while ((desceram + subiram) % 2 != 0);

        int total = desceram + subiram;
        int duracao = total == 0 ? 1 : total / 2;
        return new MovimentoEstacao(desceram, subiram, duracao);
    }

    private int sortearPassageirosIniciais() {
        return 10 + random.nextInt(41);
    }

    private boolean simulacaoEncerrada() {
        if (minutoAtual <= HORARIO_FIM_PARTIDAS) {
            return false;
        }

        boolean todasPartidasLancadas = agenda.stream().allMatch(AgendamentoPartida::isLancado);
        return todasPartidasLancadas
            && filaAguardandoEntradaA.isEmpty()
            && filaAguardandoEntradaB.isEmpty()
            && trensAtivos.isEmpty();
    }

    private void finalizarSimulacao() throws IOException {
        if (relatorioGerado) {
            return;
        }
        geradorRelatorio.gerar(linha.getEstacoes(), trensFinalizados.size());
        relatorioGerado = true;
    }

    private boolean aguardarProximaTecla() throws IOException {
        String sistema = System.getProperty("os.name", "").toLowerCase();
        if (sistema.contains("win")) {
            try {
                Process processo = new ProcessBuilder("cmd", "/c", "pause > nul").inheritIO().start();
                return processo.waitFor() == 0;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Leitura interativa interrompida.", e);
            } catch (IOException e) {
                // Fallback para ambientes sem suporte ao pause do Windows.
            }
        }

        int tecla = System.in.read();
        if (tecla == -1) {
            return false;
        }

        while (System.in.available() > 0) {
            if (System.in.read() == -1) {
                break;
            }
        }
        return true;
    }

    private String resumirTrensAtivos() {
        if (trensAtivos.isEmpty()) {
            return "nenhum";
        }

        StringBuilder resumo = new StringBuilder();
        for (Trem trem : trensAtivos) {
            if (!resumo.isEmpty()) {
                resumo.append(" | ");
            }
            resumo.append(trem.getCodigo())
                .append("(")
                .append(trem.getDirecao().getDescricao())
                .append(", ")
                .append(trem.getEstado())
                .append(", ")
                .append(linha.descreverPosicao(trem.getNoAtual()))
                .append(", km ")
                .append(trem.getNoAtual().getIndiceKm())
                .append(", pos ")
                .append(trem.getNoAtual().getPosicaoLinear());

            if (!trem.getUltimoMotivoEspera().isBlank()) {
                resumo.append(", espera: ")
                    .append(trem.getUltimoMotivoEspera());
            }

            resumo.append(")");
        }
        return resumo.toString();
    }
}
