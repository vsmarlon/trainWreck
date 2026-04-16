import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LinhaFerroviaria {
    private final int numeroEstacoes;
    private final List<NoTrilho> nos;
    private final List<Estacao> estacoes;
    private final List<Trecho> trechos;
    private final List<NoTrilho> desvios;
    private final NoTrilho pontoA;
    private final NoTrilho pontoB;

    private LinhaFerroviaria(
        int numeroEstacoes,
        List<NoTrilho> nos,
        List<Estacao> estacoes,
        List<Trecho> trechos,
        List<NoTrilho> desvios,
        NoTrilho pontoA,
        NoTrilho pontoB
    ) {
        this.numeroEstacoes = numeroEstacoes;
        this.nos = nos;
        this.estacoes = estacoes;
        this.trechos = trechos;
        this.desvios = desvios;
        this.pontoA = pontoA;
        this.pontoB = pontoB;
    }

    public static LinhaFerroviaria construir(int numeroEstacoes) {
        List<NoTrilho> nos = new ArrayList<>();
        int kmAtual = 0;
        int posicaoLinear = 0;

        NoTrilho pontoA = new NoTrilho(kmAtual, posicaoLinear++, TipoNo.PONTO_A, "Ponto A");
        nos.add(pontoA);

        List<Estacao> estacoes = new ArrayList<>();
        List<Trecho> trechos = new ArrayList<>();
        NoTrilho paradaAtual = pontoA;

        for (int i = 0; i <= numeroEstacoes; i++) {
            NoTrilho paradaEsquerda = paradaAtual;

            List<NoTrilho> nosDoTrecho = new ArrayList<>();
            for (int km = 1; km <= 20; km++) {
                NoTrilho no = new NoTrilho(kmAtual + km, posicaoLinear++, TipoNo.TRILHO, "Km " + (kmAtual + km));
                conectarParadaOuNoAnterior(nos, no);
                nos.add(no);
                nosDoTrecho.add(no);
            }

            kmAtual += 20;
            NoTrilho paradaDireita;
            if (i < numeroEstacoes) {
                paradaDireita = new NoTrilho(kmAtual, posicaoLinear++, TipoNo.ESTACAO, "Estacao " + (i + 1));
                Estacao estacao = new Estacao(i + 1, paradaDireita.getNome());
                estacao.setNo(paradaDireita);
                paradaDireita.setEstacao(estacao);
                estacoes.add(estacao);
            } else {
                paradaDireita = new NoTrilho(kmAtual, posicaoLinear++, TipoNo.PONTO_B, "Ponto B");
            }

            conectarParadaOuNoAnterior(nos, paradaDireita);
            nos.add(paradaDireita);

            Trecho trecho = new Trecho(i + 1, paradaEsquerda, paradaDireita);
            trechos.add(trecho);

            for (NoTrilho no : nosDoTrecho) {
                no.setTrecho(trecho);
            }

            paradaAtual = paradaDireita;
        }

        NoTrilho pontoB = paradaAtual;

        List<NoTrilho> desvios = new ArrayList<>();
        for (Estacao estacao : estacoes) {
            NoTrilho noAntes = estacao.getNo().getAnterior();
            NoTrilho noDepois = estacao.getNo().getProximo();

            NoTrilho desvioLadoA = new NoTrilho(
                noAntes.getIndiceKm(),
                noAntes.getPosicaoLinear(),
                TipoNo.DESVIO,
                "Desvio lado A de " + estacao.getNome()
            );
            desvioLadoA.setAnterior(noAntes);
            desvioLadoA.setProximo(estacao.getNo());
            desvioLadoA.setTrecho(noAntes.getTrecho());
            estacao.setDesvioLadoA(desvioLadoA);
            desvios.add(desvioLadoA);

            NoTrilho desvioLadoB = new NoTrilho(
                noDepois.getIndiceKm(),
                noDepois.getPosicaoLinear(),
                TipoNo.DESVIO,
                "Desvio lado B de " + estacao.getNome()
            );
            desvioLadoB.setAnterior(estacao.getNo());
            desvioLadoB.setProximo(noDepois);
            desvioLadoB.setTrecho(noDepois.getTrecho());
            estacao.setDesvioLadoB(desvioLadoB);
            desvios.add(desvioLadoB);
        }

        return new LinhaFerroviaria(numeroEstacoes, nos, estacoes, trechos, desvios, pontoA, pontoB);
    }

    private static void conectarParadaOuNoAnterior(List<NoTrilho> nos, NoTrilho novoNo) {
        if (nos.isEmpty()) {
            return;
        }

        NoTrilho anterior = nos.get(nos.size() - 1);
        anterior.setProximo(novoNo);
        novoNo.setAnterior(anterior);
    }

    public int getNumeroEstacoes() {
        return numeroEstacoes;
    }

    public int getTotalKm() {
        return (numeroEstacoes + 1) * 20;
    }

    public List<NoTrilho> getNos() {
        return Collections.unmodifiableList(nos);
    }

    public List<Estacao> getEstacoes() {
        return Collections.unmodifiableList(estacoes);
    }

    public List<Trecho> getTrechos() {
        return Collections.unmodifiableList(trechos);
    }

    public List<NoTrilho> getDesvios() {
        return Collections.unmodifiableList(desvios);
    }

    public NoTrilho getPontoA() {
        return pontoA;
    }

    public NoTrilho getPontoB() {
        return pontoB;
    }

    public NoTrilho getTerminal(Direcao direcao) {
        return direcao == Direcao.A_PARA_B ? pontoA : pontoB;
    }

    public int indiceDaParada(NoTrilho no) {
        if (!no.ehParada()) {
            return -1;
        }

        if (no.getTipo() == TipoNo.PONTO_A) {
            return 0;
        }

        if (no.getTipo() == TipoNo.PONTO_B) {
            return numeroEstacoes + 1;
        }

        return no.getEstacao().getNumero();
    }

    public String rotuloParada(int indiceParada) {
        if (indiceParada == 0) {
            return "[A]";
        }

        if (indiceParada == numeroEstacoes + 1) {
            return "[B]";
        }

        return "[" + indiceParada + "]";
    }

    public String descreverPosicao(NoTrilho no) {
        if (no.ehParada()) {
            return no.getNome();
        }

        if (no.ehDesvio()) {
            return no.getNome();
        }

        Trecho trecho = no.getTrecho();
        if (trecho == null) {
            return "km " + no.getIndiceKm();
        }

        return "entre " + trecho.getParadaEsquerda().getNome() + " e " + trecho.getParadaDireita().getNome();
    }
}
