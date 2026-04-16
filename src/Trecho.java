public class Trecho {
    private final int id;
    private final NoTrilho paradaEsquerda;
    private final NoTrilho paradaDireita;

    public Trecho(int id, NoTrilho paradaEsquerda, NoTrilho paradaDireita) {
        this.id = id;
        this.paradaEsquerda = paradaEsquerda;
        this.paradaDireita = paradaDireita;
    }

    public int getId() {
        return id;
    }

    public NoTrilho getParadaEsquerda() {
        return paradaEsquerda;
    }

    public NoTrilho getParadaDireita() {
        return paradaDireita;
    }

    public String getNome() {
        return paradaEsquerda.getNome() + " <-> " + paradaDireita.getNome();
    }
}
