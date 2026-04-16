public class NoTrilho {
    private final int indiceKm;
    private final int posicaoLinear;
    private TipoNo tipo;
    private String nome;
    private NoTrilho anterior;
    private NoTrilho proximo;
    private Trem ocupante;
    private Trecho trecho;
    private Estacao estacao;

    public NoTrilho(int indiceKm, TipoNo tipo, String nome) {
        this(indiceKm, indiceKm, tipo, nome);
    }

    public NoTrilho(int indiceKm, int posicaoLinear, TipoNo tipo, String nome) {
        this.indiceKm = indiceKm;
        this.posicaoLinear = posicaoLinear;
        this.tipo = tipo;
        this.nome = nome;
    }

    public int getIndiceKm() {
        return indiceKm;
    }

    public int getPosicaoLinear() {
        return posicaoLinear;
    }

    public TipoNo getTipo() {
        return tipo;
    }

    public void setTipo(TipoNo tipo) {
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public NoTrilho getAnterior() {
        return anterior;
    }

    public void setAnterior(NoTrilho anterior) {
        this.anterior = anterior;
    }

    public NoTrilho getProximo() {
        return proximo;
    }

    public void setProximo(NoTrilho proximo) {
        this.proximo = proximo;
    }

    public Trem getOcupante() {
        return ocupante;
    }

    public void setOcupante(Trem ocupante) {
        this.ocupante = ocupante;
    }

    public Trecho getTrecho() {
        return trecho;
    }

    public void setTrecho(Trecho trecho) {
        this.trecho = trecho;
    }

    public Estacao getEstacao() {
        return estacao;
    }

    public void setEstacao(Estacao estacao) {
        this.estacao = estacao;
    }

    public NoTrilho vizinho(Direcao direcao) {
        return direcao == Direcao.A_PARA_B ? proximo : anterior;
    }

    public boolean ehParada() {
        return tipo == TipoNo.PONTO_A || tipo == TipoNo.PONTO_B || tipo == TipoNo.ESTACAO;
    }

    public boolean ehTerminal() {
        return tipo == TipoNo.PONTO_A || tipo == TipoNo.PONTO_B;
    }

    public boolean ehEstacao() {
        return tipo == TipoNo.ESTACAO;
    }

    public boolean ehDesvio() {
        return tipo == TipoNo.DESVIO;
    }
}
