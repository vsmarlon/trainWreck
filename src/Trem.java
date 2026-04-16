public class Trem {
    private final int id;
    private final String codigo;
    private final Direcao direcao;
    private final int horarioPlanejado;
    private final int horarioRealSaida;
    private NoTrilho noAtual;
    private EstadoTrem estado;
    private int passageiros;
    private int minutosRestantesParado;
    private String ultimoMotivoEspera;

    public Trem(int id, Direcao direcao, int horarioPlanejado, int horarioRealSaida, int passageiros, NoTrilho noAtual) {
        this.id = id;
        this.codigo = String.format("T%02d", id);
        this.direcao = direcao;
        this.horarioPlanejado = horarioPlanejado;
        this.horarioRealSaida = horarioRealSaida;
        this.passageiros = passageiros;
        this.noAtual = noAtual;
        this.estado = EstadoTrem.EM_MOVIMENTO;
        this.minutosRestantesParado = 0;
        this.ultimoMotivoEspera = "";
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public int getHorarioPlanejado() {
        return horarioPlanejado;
    }

    public int getHorarioRealSaida() {
        return horarioRealSaida;
    }

    public NoTrilho getNoAtual() {
        return noAtual;
    }

    public void setNoAtual(NoTrilho noAtual) {
        this.noAtual = noAtual;
    }

    public EstadoTrem getEstado() {
        return estado;
    }

    public void setEstado(EstadoTrem estado) {
        this.estado = estado;
    }

    public int getPassageiros() {
        return passageiros;
    }

    public void setPassageiros(int passageiros) {
        this.passageiros = passageiros;
    }

    public int getMinutosRestantesParado() {
        return minutosRestantesParado;
    }

    public void setMinutosRestantesParado(int minutosRestantesParado) {
        this.minutosRestantesParado = minutosRestantesParado;
    }

    public void decrementarMinutoParado() {
        if (minutosRestantesParado > 0) {
            minutosRestantesParado--;
        }
    }

    public String getUltimoMotivoEspera() {
        return ultimoMotivoEspera;
    }

    public void setUltimoMotivoEspera(String ultimoMotivoEspera) {
        this.ultimoMotivoEspera = ultimoMotivoEspera;
    }

    public void limparMotivoEspera() {
        this.ultimoMotivoEspera = "";
    }

    public boolean podeTentarMover() {
        return estado == EstadoTrem.EM_MOVIMENTO || estado == EstadoTrem.PARADO_DESVIO;
    }
}
