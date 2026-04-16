import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GeradorRelatorio {
    private final Path caminho;

    public GeradorRelatorio(Path caminho) {
        this.caminho = caminho;
    }

    public void gerar(List<Estacao> estacoes, int totalTrensConcluidos) throws IOException {
        if (caminho.getParent() != null) {
            Files.createDirectories(caminho.getParent());
        }

        List<String> linhas = new ArrayList<>();
        linhas.add("RELATORIO FINAL DA SIMULACAO DE TREM");
        linhas.add("Periodo de partidas: 08:00 ate 17:30");
        linhas.add("Total de trens concluidos: " + totalTrensConcluidos);
        linhas.add("");

        for (Estacao estacao : estacoes) {
            linhas.add(estacao.getNome());
            linhas.add("  Total que subiu: " + estacao.getTotalSubiram());
            linhas.add("  Total que desceu: " + estacao.getTotalDesceram());
            linhas.add("");
        }

        Files.write(caminho, linhas, StandardCharsets.UTF_8);
    }
}
