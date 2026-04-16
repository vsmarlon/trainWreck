public record MovimentoEstacao(int desceram, int subiram, int duracaoMinutos) {
    public int totalPessoas() {
        return desceram + subiram;
    }
}
