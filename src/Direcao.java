public enum Direcao {
    A_PARA_B(1, "A->B", "Ponto A", "Ponto B", ">"),
    B_PARA_A(-1, "B->A", "Ponto B", "Ponto A", "<");

    private final int delta;
    private final String descricao;
    private final String origem;
    private final String destino;
    private final String simbolo;

    Direcao(int delta, String descricao, String origem, String destino, String simbolo) {
        this.delta = delta;
        this.descricao = descricao;
        this.origem = origem;
        this.destino = destino;
        this.simbolo = simbolo;
    }

    public int getDelta() {
        return delta;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public String getSimbolo() {
        return simbolo;
    }
}
