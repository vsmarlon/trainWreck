public class AgendamentoPartida {
    private final int horarioPlanejado;
    private final Direcao direcao;
    private boolean lancado;

    public AgendamentoPartida(int horarioPlanejado, Direcao direcao) {
        this.horarioPlanejado = horarioPlanejado;
        this.direcao = direcao;
        this.lancado = false;
    }

    public int getHorarioPlanejado() {
        return horarioPlanejado;
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public boolean isLancado() {
        return lancado;
    }

    public void marcarLancado() {
        this.lancado = true;
    }
}
