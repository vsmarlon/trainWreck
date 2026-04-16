public class Estacao {
    private final int numero;
    private final String nome;
    private NoTrilho no;
    private NoTrilho desvioLadoA;
    private NoTrilho desvioLadoB;
    private int totalSubiram;
    private int totalDesceram;

    public Estacao(int numero, String nome) {
        this.numero = numero;
        this.nome = nome;
    }

    public int getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public NoTrilho getNo() {
        return no;
    }

    public void setNo(NoTrilho no) {
        this.no = no;
    }

    public NoTrilho getDesvioLadoA() {
        return desvioLadoA;
    }

    public void setDesvioLadoA(NoTrilho desvioLadoA) {
        this.desvioLadoA = desvioLadoA;
    }

    public NoTrilho getDesvioLadoB() {
        return desvioLadoB;
    }

    public void setDesvioLadoB(NoTrilho desvioLadoB) {
        this.desvioLadoB = desvioLadoB;
    }

    public NoTrilho getDesvioDeChegada(Direcao direcao) {
        return direcao == Direcao.A_PARA_B ? desvioLadoA : desvioLadoB;
    }

    public int getTotalSubiram() {
        return totalSubiram;
    }

    public int getTotalDesceram() {
        return totalDesceram;
    }

    public void registrarMovimento(int subiram, int desceram) {
        totalSubiram += subiram;
        totalDesceram += desceram;
    }
}
