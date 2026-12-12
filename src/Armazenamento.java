import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

// Define onde o jogo guarda seus arquivos: tudo fica dentro da pasta "dados/"
//   dados/usuarios.txt                -> usuários e senhas
//   dados/estatisticas/<usuario>.dat  -> estatísticas de cada jogador
public final class Armazenamento {

    private Armazenamento() { } // classe utilitária, não deve ser instanciada

    private static final Path PASTA_DADOS = Paths.get("dados");
    private static final Path PASTA_ESTATISTICAS = PASTA_DADOS.resolve("estatisticas");

    // Caminho do arquivo de usuários
    public static String arquivoUsuarios() {
        prepararPastas();
        return PASTA_DADOS.resolve("usuarios.txt").toString();
    }

    // Caminho do arquivo de estatísticas de um jogador
    public static String arquivoEstatisticas(String usuario) {
        prepararPastas();
        String nome = (usuario == null || usuario.isBlank()) ? "convidado" : usuario;
        // troca caracteres que não podem aparecer em nomes de arquivo
        nome = nome.replaceAll("[^\\p{L}\\p{N}._-]", "_");
        return PASTA_ESTATISTICAS.resolve(nome + ".dat").toString();
    }

    // Cria as pastas (se ainda não existirem) e traz arquivos de versões antigas
    private static void prepararPastas() {
        try {
            Files.createDirectories(PASTA_ESTATISTICAS);
            migrarArquivosAntigos();
        } catch (IOException e) {
            System.err.println("Não foi possível criar a pasta de dados: " + e.getMessage());
        }
    }

    // Versões anteriores salvavam usuarios.txt e estatisticas_<usuario>.dat soltos
    // na pasta do jogo; aqui eles são movidos para dentro de "dados/".
    private static void migrarArquivosAntigos() throws IOException {
        Path antigoUsuarios = Paths.get("usuarios.txt");
        Path novoUsuarios = PASTA_DADOS.resolve("usuarios.txt");
        if (Files.exists(antigoUsuarios) && !Files.exists(novoUsuarios)) {
            Files.move(antigoUsuarios, novoUsuarios);
        }

        File[] antigos = new File(".").listFiles((dir, nome) ->
            nome.startsWith("estatisticas_") && nome.endsWith(".dat"));
        if (antigos == null) return;
        for (File f : antigos) {
            String usuario = f.getName().substring("estatisticas_".length(), f.getName().length() - 4);
            Path destino = PASTA_ESTATISTICAS.resolve(usuario + ".dat");
            if (!Files.exists(destino)) {
                Files.move(f.toPath(), destino, StandardCopyOption.ATOMIC_MOVE);
            }
        }
    }
}
