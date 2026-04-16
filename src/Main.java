import java.io.IOException;
import java.util.Random;

public class Main {
    public static void main(String[] args) throws IOException {
        Simulador simulador = new Simulador(new Random());
        simulador.executarInterativo();
    }
}
