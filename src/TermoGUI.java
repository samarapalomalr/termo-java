import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleConsumer;

// Classe principal da interface gráfica do jogo
public class TermoGUI extends JFrame {
    private static final int LINHAS = 6;
    private static final int COLUNAS = 5;
    private static final int TAM_PECA = 58;
    private static final int ESPACO = 7;

    // Estado visual de uma peça do tabuleiro ou de uma tecla
    private enum Estado { VAZIO, DIGITADO, CINZA, AMARELO, VERDE }

    private TermoGame jogo;
    private Estatisticas estatisticas;
    private PalavraUtils palavraUtils;
    private UsuarioManager usuarioManager;
    private String usuarioAtual = null;

    // Tabuleiro e teclado
    private final Peca[][] pecas = new Peca[LINHAS][COLUNAS];
    private final Map<Character, Tecla> teclas = new HashMap<>();
    private Tecla teclaEnter, teclaApagar;
    private Tabuleiro tabuleiro;
    private int linhaAtual = 0;
    private final StringBuilder palpite = new StringBuilder();
    private boolean animando = false;
    private boolean partidaEncerrada = false;

    // Painel de informações
    private JLabel labelJogador;
    private JLabel valorPartidas, valorVitorias, valorDerrotas, valorTentativas;
    private Aviso aviso;

    // Construtor antigo, mantém compatibilidade usando valores padrão
    public TermoGUI(String caminhoArquivoPalavras) {
        this(caminhoArquivoPalavras, Armazenamento.arquivoEstatisticas(null), null);
    }

    // Construtor para quando houver usuário e arquivo de estatísticas personalizados
    public TermoGUI(String caminhoArquivoPalavras, String caminhoArquivoEstatisticas, String usuario) {
        try {
            palavraUtils = new PalavraUtils(caminhoArquivoPalavras);
            usuarioManager = new UsuarioManager();
            usuarioAtual = usuario;
            estatisticas = new Estatisticas(caminhoArquivoEstatisticas);

            configurarUI();
            iniciarNovaPartida();

            if (usuarioAtual != null) {
                SwingUtilities.invokeLater(() -> mostrarAviso("Bem-vindo(a), " + usuarioAtual + "!", Tema.VERDE));
            }
        } catch (Exception e) {
            Tema.mensagem(this, "Erro ao iniciar o jogo", String.valueOf(e.getMessage()), Tema.ERRO);
            System.exit(1);
        }
    }

    // ============================== INTERFACE ==============================

    // Configurações da interface gráfica
    private void configurarUI() {
        setTitle("TERMO - Jogo de Palavras");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));
        setContentPane(raiz);

        raiz.add(criarTopo(), BorderLayout.NORTH);

        // Tabuleiro centralizado
        tabuleiro = new Tabuleiro();
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        centro.add(tabuleiro, gbc);
        gbc.gridy = 1;
        centro.add(criarLegenda(), gbc);
        raiz.add(centro, BorderLayout.CENTER);

        // Teclado virtual e barra de ações
        JPanel baixo = new JPanel();
        baixo.setOpaque(false);
        baixo.setLayout(new BoxLayout(baixo, BoxLayout.Y_AXIS));
        baixo.add(criarTeclado());
        baixo.add(Box.createVerticalStrut(16));
        baixo.add(criarBarraAcoes());
        raiz.add(baixo, BorderLayout.SOUTH);

        // Aviso flutuante (fica por cima de tudo)
        aviso = new Aviso();
        getLayeredPane().add(aviso, JLayeredPane.POPUP_LAYER);

        configurarTeclado();

        setSize(580, 900);
        setMinimumSize(new Dimension(540, 820));
        setLocationRelativeTo(null);
        setVisible(true);
        tabuleiro.requestFocusInWindow();
    }

    // Topo: logo, jogador e informações do jogo
    private JPanel criarTopo() {
        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));

        JPanel linha1 = new JPanel(new BorderLayout());
        linha1.setOpaque(false);
        JPanel logo = Tema.logo(30);
        ((FlowLayout) logo.getLayout()).setAlignment(FlowLayout.LEFT);
        linha1.add(logo, BorderLayout.WEST);

        labelJogador = new JLabel();
        labelJogador.setFont(Tema.fonte(Font.BOLD, 14));
        labelJogador.setForeground(Tema.TEXTO);
        labelJogador.setOpaque(false);
        labelJogador.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        JPanel chip = new Tema.Cartao(18);
        chip.setLayout(new BorderLayout());
        chip.add(labelJogador);
        JPanel chipWrap = new JPanel(new GridBagLayout());
        chipWrap.setOpaque(false);
        chipWrap.add(chip);
        linha1.add(chipWrap, BorderLayout.EAST);

        // Informações do jogo e da partida
        JPanel infos = new JPanel(new GridLayout(1, 4, 10, 0));
        infos.setOpaque(false);
        valorPartidas = new JLabel();
        valorVitorias = new JLabel();
        valorDerrotas = new JLabel();
        valorTentativas = new JLabel();
        infos.add(criarInfo("Partidas", valorPartidas, Tema.TEXTO));
        infos.add(criarInfo("Vitórias", valorVitorias, Tema.VERDE));
        infos.add(criarInfo("Derrotas", valorDerrotas, Tema.ERRO));
        infos.add(criarInfo("Tentativas", valorTentativas, Tema.AMARELO));

        topo.add(linha1);
        topo.add(Box.createVerticalStrut(14));
        topo.add(infos);
        return topo;
    }

    // Cartão pequeno com um número e uma legenda
    private JPanel criarInfo(String legenda, JLabel valor, Color cor) {
        Tema.Cartao c = new Tema.Cartao(14);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        valor.setFont(Tema.fonte(Font.BOLD, 20));
        valor.setForeground(cor);
        valor.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l = new JLabel(legenda);
        l.setFont(Tema.fonte(Font.PLAIN, 12));
        l.setForeground(Tema.TEXTO_SUAVE);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(valor);
        c.add(l);
        return c;
    }

    // Legenda: o que significa cada cor
    private JPanel criarLegenda() {
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        legenda.setOpaque(false);
        Object[][] itens = {
            {Tema.VERDE, "Lugar certo"},
            {Tema.AMARELO, "Na palavra, outro lugar"},
            {Tema.CINZA, "Não está na palavra"}
        };
        for (Object[] it : itens) {
            JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            item.setOpaque(false);
            item.add(new Tema.BlocoLetra('A', (Color) it[0], 22));
            JLabel l = new JLabel((String) it[1]);
            l.setFont(Tema.fonte(Font.PLAIN, 12));
            l.setForeground(Tema.TEXTO_SUAVE);
            item.add(l);
            legenda.add(item);
        }
        return legenda;
    }

    // Teclado virtual: mostra as letras já usadas com as cores das dicas
    private JPanel criarTeclado() {
        String[] linhas = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
        JPanel teclado = new JPanel();
        teclado.setOpaque(false);
        teclado.setLayout(new BoxLayout(teclado, BoxLayout.Y_AXIS));

        for (int i = 0; i < linhas.length; i++) {
            JPanel linha = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            linha.setOpaque(false);
            if (i == 2) {
                teclaEnter = new Tecla("ENTER", 74, this::enviarPalpite);
                linha.add(teclaEnter);
            }
            for (char c : linhas[i].toCharArray()) {
                Tecla t = new Tecla(String.valueOf(c), 42, () -> digitar(c));
                teclas.put(c, t);
                linha.add(t);
            }
            if (i == 2) {
                teclaApagar = new Tecla("APAGAR", 74, this::apagar);
                linha.add(teclaApagar);
            }
            teclado.add(linha);
            if (i < linhas.length - 1) teclado.add(Box.createVerticalStrut(7));
        }
        return teclado;
    }

    // Barra com as ações do jogo
    private JPanel criarBarraAcoes() {
        JPanel barra = new JPanel(new GridLayout(1, 4, 10, 0));
        barra.setOpaque(false);
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        Tema.BotaoArredondado nova = new Tema.BotaoArredondado("Nova partida", Tema.VERDE, Color.WHITE);
        nova.addActionListener(e -> {
            iniciarNovaPartida();
            mostrarAviso("Nova palavra sorteada. Boa sorte!", Tema.VERDE);
        });

        Tema.BotaoArredondado stats = new Tema.BotaoArredondado("Estatísticas", Tema.SUPERFICIE, Tema.TEXTO);
        stats.addActionListener(e -> mostrarEstatisticas());

        Tema.BotaoArredondado login = new Tema.BotaoArredondado("Trocar conta", Tema.SUPERFICIE, Tema.TEXTO);
        login.addActionListener(e -> fazerLogin());

        Tema.BotaoArredondado sair = new Tema.BotaoArredondado("Sair", Tema.SUPERFICIE, Tema.TEXTO_SUAVE);
        sair.addActionListener(e -> {
            mostrarEstatisticas();
            System.exit(0);
        });

        for (Tema.BotaoArredondado b : new Tema.BotaoArredondado[]{nova, stats, login, sair}) {
            b.setFont(Tema.fonte(Font.BOLD, 13));
            b.setPreferredSize(new Dimension(120, 44));
            barra.add(b);
        }
        return barra;
    }

    // Captura o teclado físico: letras, Enter e Backspace
    private void configurarTeclado() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            Window janela = e.getComponent() == null ? null
                : (e.getComponent() instanceof Window ? (Window) e.getComponent()
                : SwingUtilities.getWindowAncestor(e.getComponent()));
            if (janela != this) return false; // ignora teclas digitadas em outras janelas

            if (e.getID() == KeyEvent.KEY_PRESSED) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) { teclaEnter.pressionar(); enviarPalpite(); return true; }
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) { teclaApagar.pressionar(); apagar(); return true; }
            } else if (e.getID() == KeyEvent.KEY_TYPED) {
                String letra = removerAcentos(String.valueOf(e.getKeyChar())).toUpperCase();
                if (letra.length() == 1 && letra.charAt(0) >= 'A' && letra.charAt(0) <= 'Z') {
                    Tecla t = teclas.get(letra.charAt(0));
                    if (t != null) t.pressionar(); // mostra a tecla virtual sendo apertada
                    digitar(letra.charAt(0));
                    return true;
                }
            }
            return false;
        });
    }

    // ============================== JOGO ==============================

    // Inicia uma nova partida
    private void iniciarNovaPartida() {
        String palavraSecreta = palavraUtils.sortearPalavra();
        jogo = new TermoGame(palavraSecreta, estatisticas);

        linhaAtual = 0;
        palpite.setLength(0);
        animando = false;
        partidaEncerrada = false;

        if (tabuleiro != null) {
            for (Peca[] linha : pecas) for (Peca p : linha) p.limpar();
            tabuleiro.posicionar();
            for (Tecla t : teclas.values()) t.setEstado(Estado.VAZIO);
            atualizarPainel();
            tabuleiro.requestFocusInWindow();
        }
    }

    // Adiciona uma letra ao palpite atual
    private void digitar(char letra) {
        if (animando || partidaEncerrada || palpite.length() >= COLUNAS) return;
        Peca p = pecas[linhaAtual][palpite.length()];
        palpite.append(letra);
        p.setLetra(letra);
        p.estado = Estado.DIGITADO;
        p.animarEntrada();
    }

    // Apaga a última letra digitada
    private void apagar() {
        if (animando || partidaEncerrada || palpite.length() == 0) return;
        palpite.deleteCharAt(palpite.length() - 1);
        pecas[linhaAtual][palpite.length()].limpar();
    }

    // Processa a tentativa do jogador
    private void enviarPalpite() {
        if (animando || partidaEncerrada) return;
        String tentativa = palpite.toString();

        if (tentativa.length() != COLUNAS) {
            mostrarAviso("A palavra deve ter 5 letras", Tema.ERRO);
            tremerLinha();
            return;
        }
        if (!palavraUtils.contem(tentativa)) {
            mostrarAviso("Essa palavra não está na lista", Tema.ERRO);
            tremerLinha();
            return;
        }
        if (!jogo.tentativa(tentativa)) {
            mostrarAviso("Você já tentou essa palavra", Tema.AMARELO);
            tremerLinha();
            return;
        }

        // Revela as cores da linha, uma peça por vez
        char[] resultado = calcularResultado(tentativa, jogo.getPalavraSecreta());
        animando = true;
        final int linha = linhaAtual;
        for (int i = 0; i < COLUNAS; i++) {
            Estado e = resultado[i] == 'V' ? Estado.VERDE : resultado[i] == 'A' ? Estado.AMARELO : Estado.CINZA;
            final boolean ultima = (i == COLUNAS - 1);
            pecas[linha][i].revelar(e, i * 260, ultima ? () -> aposRevelar(tentativa, resultado) : null);
        }
    }

    // Executado quando a última peça termina de virar
    private void aposRevelar(String tentativa, char[] resultado) {
        // Atualiza as cores do teclado (verde > amarelo > cinza)
        for (int i = 0; i < COLUNAS; i++) {
            Tecla t = teclas.get(tentativa.charAt(i));
            if (t == null) continue;
            Estado novo = resultado[i] == 'V' ? Estado.VERDE : resultado[i] == 'A' ? Estado.AMARELO : Estado.CINZA;
            if (novo.ordinal() > t.estado.ordinal()) t.setEstado(novo);
        }
        atualizarPainel();

        if (jogo.venceu()) {
            partidaEncerrada = true;
            comemorar(linhaAtual);
            String[] elogios = {"Genial!", "Magnífico!", "Impressionante!", "Excelente!", "Muito bem!", "Ufa, foi por pouco!"};
            mostrarAviso(elogios[Math.min(linhaAtual, elogios.length - 1)], Tema.VERDE);
            Timer t = new Timer(1500, ev -> mostrarResultado(true));
            t.setRepeats(false);
            t.start();
        } else if (jogo.terminou()) {
            partidaEncerrada = true;
            Timer t = new Timer(500, ev -> mostrarResultado(false));
            t.setRepeats(false);
            t.start();
        } else {
            linhaAtual++;
            palpite.setLength(0);
        }
        animando = false;
    }

    // Calcula o resultado da tentativa comparando com a palavra secreta
    // V = posição certa, A = está na palavra em outra posição, - = não está
    private char[] calcularResultado(String tentativa, String palavraSecreta) {
        char[] resultado = new char[5];
        boolean[] letraUsada = new boolean[5];

        // Verifica letras corretas na posição
        for (int i = 0; i < 5; i++) {
            if (tentativa.charAt(i) == palavraSecreta.charAt(i)) {
                resultado[i] = 'V';
                letraUsada[i] = true;
            } else {
                resultado[i] = '-';
            }
        }

        // Verifica letras corretas fora da posição
        for (int i = 0; i < 5; i++) {
            if (resultado[i] == '-') {
                char c = tentativa.charAt(i);
                for (int j = 0; j < 5; j++) {
                    if (!letraUsada[j] && palavraSecreta.charAt(j) == c) {
                        resultado[i] = 'A';
                        letraUsada[j] = true;
                        break;
                    }
                }
            }
        }
        return resultado;
    }

    // Atualiza as informações do jogo e da partida
    private void atualizarPainel() {
        labelJogador.setText("Jogador: " + (usuarioAtual != null ? usuarioAtual : "Convidado"));
        valorPartidas.setText(String.valueOf(estatisticas.getPartidas()));
        valorVitorias.setText(String.valueOf(estatisticas.getVitorias()));
        valorDerrotas.setText(String.valueOf(estatisticas.getDerrotas()));
        valorTentativas.setText(jogo.getTentativasRestantes() + " / " + LINHAS);
    }

    // Faz o login do usuário
    private void fazerLogin() {
        String usuario = usuarioManager.loginOuCadastrar(this);
        if (usuario != null) {
            usuarioAtual = usuario;
            estatisticas = new Estatisticas(Armazenamento.arquivoEstatisticas(usuarioAtual));
            iniciarNovaPartida(); // Reinicia a partida para usar as estatísticas do novo usuário
            mostrarAviso("Bem-vindo(a), " + usuarioAtual + "!", Tema.VERDE);
        }
    }

    private static String removerAcentos(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    // ============================== ANIMAÇÕES ==============================

    // Executa uma animação de "duracao" ms, chamando "passo" com o progresso de 0 a 1
    private static void animar(int duracao, int atraso, DoubleConsumer passo, Runnable fim) {
        final long[] inicio = {-1};
        Timer timer = new Timer(15, null);
        timer.setInitialDelay(atraso);
        timer.addActionListener(e -> {
            long agora = System.currentTimeMillis();
            if (inicio[0] < 0) inicio[0] = agora;
            double t = Math.min(1.0, (agora - inicio[0]) / (double) duracao);
            passo.accept(t);
            if (t >= 1.0) {
                timer.stop();
                if (fim != null) fim.run();
            }
        });
        timer.start();
    }

    // Faz a linha atual tremer quando o palpite é inválido
    private void tremerLinha() {
        final int linha = linhaAtual;
        animando = true;
        animar(420, 0, t -> {
            int dx = (int) Math.round(Math.sin(t * Math.PI * 6) * 9 * (1 - t));
            for (Peca p : pecas[linha]) p.deslocX = dx;
            tabuleiro.posicionar();
        }, () -> animando = false);
    }

    // Faz as peças da linha vencedora pularem uma após a outra
    private void comemorar(int linha) {
        for (int i = 0; i < COLUNAS; i++) {
            Peca p = pecas[linha][i];
            animar(450, i * 100, t -> {
                p.deslocY = (int) Math.round(-Math.sin(t * Math.PI) * 16);
                tabuleiro.posicionar();
            }, null);
        }
    }

    // Mostra uma mensagem flutuante por alguns segundos
    private void mostrarAviso(String texto, Color cor) {
        aviso.mostrar(texto, cor);
    }

    // ============================== JANELAS (CARDS) ==============================

    // Grade com os números das estatísticas
    private JPanel gradeEstatisticas() {
        int partidas = estatisticas.getPartidas();
        int pct = partidas == 0 ? 0 : Math.round(100f * estatisticas.getVitorias() / partidas);
        JPanel grade = new JPanel(new GridLayout(2, 3, 10, 10));
        grade.setOpaque(false);
        Object[][] itens = {
            {partidas, "Partidas", Tema.TEXTO},
            {estatisticas.getVitorias(), "Vitórias", Tema.VERDE},
            {pct + "%", "de vitórias", Tema.VERDE},
            {estatisticas.getDerrotas(), "Derrotas", Tema.ERRO},
            {estatisticas.getSequenciaAtual(), "Sequência atual", Tema.AMARELO},
            {estatisticas.getMelhorSequencia(), "Melhor sequência", Tema.AMARELO}
        };
        for (Object[] it : itens) {
            JLabel v = new JLabel(String.valueOf(it[0]));
            grade.add(criarInfo((String) it[1], v, (Color) it[2]));
        }
        return grade;
    }

    // Mostra as estatísticas do jogador
    private void mostrarEstatisticas() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Tema.texto("Estatísticas", Font.BOLD, 24, Tema.TEXTO));
        p.add(Box.createVerticalStrut(4));
        p.add(Tema.texto("Jogador: " + (usuarioAtual != null ? usuarioAtual : "Convidado"), Font.PLAIN, 14, Tema.TEXTO_SUAVE));
        p.add(Box.createVerticalStrut(18));
        p.add(gradeEstatisticas());
        p.add(Box.createVerticalStrut(20));

        JDialog[] ref = new JDialog[1];
        Tema.BotaoArredondado fechar = new Tema.BotaoArredondado("Fechar", Tema.VERDE, Color.WHITE);
        fechar.setAlignmentX(Component.CENTER_ALIGNMENT);
        fechar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        fechar.setPreferredSize(new Dimension(360, 44));
        fechar.addActionListener(e -> ref[0].dispose());
        p.add(fechar);

        ref[0] = Tema.criarCard(this, p);
        ref[0].setVisible(true);
    }

    // Mostra o resultado da partida (vitória ou derrota)
    private void mostrarResultado(boolean venceu) {
        String secreta = jogo.getPalavraSecreta();
        int usadas = LINHAS - jogo.getTentativasRestantes();

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Tema.texto(venceu ? "Você acertou!" : "Não foi dessa vez", Font.BOLD, 26, venceu ? Tema.VERDE : Tema.TEXTO));
        p.add(Box.createVerticalStrut(6));
        p.add(Tema.texto(venceu
            ? "Em " + usadas + (usadas == 1 ? " tentativa" : " tentativas")
            : "A palavra secreta era:", Font.PLAIN, 15, Tema.TEXTO_SUAVE));
        p.add(Box.createVerticalStrut(14));

        // Palavra secreta em blocos
        JPanel palavra = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        palavra.setOpaque(false);
        for (char c : secreta.toCharArray()) {
            palavra.add(new Tema.BlocoLetra(c, venceu ? Tema.VERDE : Tema.CINZA, 50));
        }
        p.add(palavra);
        p.add(Box.createVerticalStrut(18));
        p.add(gradeEstatisticas());
        p.add(Box.createVerticalStrut(20));

        JDialog[] ref = new JDialog[1];
        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        botoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        Tema.BotaoArredondado denovo = new Tema.BotaoArredondado("Jogar de novo", Tema.VERDE, Color.WHITE);
        denovo.setPreferredSize(new Dimension(175, 44));
        denovo.addActionListener(e -> { ref[0].dispose(); iniciarNovaPartida(); });
        Tema.BotaoArredondado fechar = new Tema.BotaoArredondado("Fechar", Tema.SUPERFICIE, Tema.TEXTO);
        fechar.setPreferredSize(new Dimension(175, 44));
        fechar.addActionListener(e -> ref[0].dispose());
        botoes.add(denovo);
        botoes.add(fechar);
        p.add(botoes);

        ref[0] = Tema.criarCard(this, p);
        ref[0].setVisible(true);
    }

    // ============================== COMPONENTES ==============================

    // Tabuleiro 6x5; posiciona as peças manualmente para permitir as animações
    private class Tabuleiro extends JPanel {
        private static final int MARGEM = 18;

        Tabuleiro() {
            super(null);
            setOpaque(false);
            setFocusable(true);
            for (int l = 0; l < LINHAS; l++) {
                for (int c = 0; c < COLUNAS; c++) {
                    pecas[l][c] = new Peca();
                    add(pecas[l][c]);
                }
            }
            int w = COLUNAS * TAM_PECA + (COLUNAS - 1) * ESPACO + 2 * MARGEM;
            int h = LINHAS * TAM_PECA + (LINHAS - 1) * ESPACO + 2 * MARGEM;
            setPreferredSize(new Dimension(w, h));
            posicionar();
        }

        void posicionar() {
            for (int l = 0; l < LINHAS; l++) {
                for (int c = 0; c < COLUNAS; c++) {
                    Peca p = pecas[l][c];
                    p.setBounds(MARGEM + c * (TAM_PECA + ESPACO) + p.deslocX,
                                MARGEM + l * (TAM_PECA + ESPACO) + p.deslocY,
                                TAM_PECA, TAM_PECA);
                }
            }
            repaint();
        }
    }

    // Peça do tabuleiro, com animações de entrada e de virada
    private class Peca extends JComponent {
        private char letra = ' ';
        private Estado estado = Estado.VAZIO;
        private double escala = 1.0;   // animação ao digitar
        private double escalaY = 1.0;  // animação de virar
        int deslocX = 0, deslocY = 0;  // tremer e pular

        void setLetra(char c) { letra = c; repaint(); }

        void limpar() {
            letra = ' ';
            estado = Estado.VAZIO;
            escala = 1.0;
            escalaY = 1.0;
            deslocX = 0;
            deslocY = 0;
            repaint();
        }

        void animarEntrada() {
            animar(130, 0, t -> { escala = 0.82 + 0.18 * t; repaint(); }, null);
        }

        // Vira a peça: na metade da animação troca para a cor do resultado
        void revelar(Estado novo, int atraso, Runnable fim) {
            final boolean[] trocou = {false};
            animar(420, atraso, t -> {
                if (t < 0.5) {
                    escalaY = 1 - t * 2;
                } else {
                    if (!trocou[0]) { estado = novo; trocou[0] = true; }
                    escalaY = (t - 0.5) * 2;
                }
                repaint();
            }, fim);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            int w = getWidth(), h = getHeight();
            AffineTransform at = new AffineTransform();
            at.translate(w / 2.0, h / 2.0);
            at.scale(escala, escala * Math.max(0.02, escalaY));
            at.translate(-w / 2.0, -h / 2.0);
            g2.transform(at);

            switch (estado) {
                case VAZIO -> {
                    g2.setColor(Tema.BORDA);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
                }
                case DIGITADO -> {
                    g2.setColor(Tema.SUPERFICIE);
                    g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                    g2.setColor(Tema.TEXTO_SUAVE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
                }
                default -> {
                    g2.setColor(corDoEstado(estado));
                    g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                }
            }
            if (letra != ' ') {
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.fonte(Font.BOLD, 30));
                Tema.textoCentralizado(g2, String.valueOf(letra), 0, 0, w, h);
            }
            g2.dispose();
        }
    }

    private static Color corDoEstado(Estado e) {
        return switch (e) {
            case VERDE -> Tema.VERDE;
            case AMARELO -> Tema.AMARELO;
            case CINZA -> Tema.CINZA;
            default -> new Color(0x3A3552);
        };
    }

    // Tecla do teclado virtual
    private class Tecla extends JComponent {
        private final String rotulo;
        private Estado estado = Estado.VAZIO;
        private boolean mouseEmCima = false;
        private double pressao = 0.0; // 1 = acabou de ser apertada, 0 = solta

        Tecla(String rotulo, int largura, Runnable acao) {
            this.rotulo = rotulo;
            setPreferredSize(new Dimension(largura, 52));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { pressionar(); acao.run(); }
                @Override public void mouseEntered(MouseEvent e) { mouseEmCima = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { mouseEmCima = false; repaint(); }
            });
        }

        void setEstado(Estado e) {
            estado = e;
            repaint();
        }

        // Animação de tecla apertada: afunda e acende, depois volta ao normal
        void pressionar() {
            animar(220, 0, t -> { pressao = 1 - t; repaint(); }, null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.suave(g);
            Color cor = corDoEstado(estado);
            if (mouseEmCima) cor = cor.brighter();
            // mistura a cor com branco enquanto a tecla está "apertada"
            float p = (float) (pressao * 0.45);
            cor = new Color(
                Math.round(cor.getRed() + (255 - cor.getRed()) * p),
                Math.round(cor.getGreen() + (255 - cor.getGreen()) * p),
                Math.round(cor.getBlue() + (255 - cor.getBlue()) * p));
            int afundar = (int) Math.round(pressao * 3);
            g2.translate(0, afundar);
            g2.setColor(cor);
            g2.fillRoundRect(afundar, 0, getWidth() - 1 - 2 * afundar, getHeight() - 1 - afundar, 10, 10);
            g2.setColor(estado == Estado.CINZA ? Tema.TEXTO_SUAVE : Color.WHITE);
            g2.setFont(Tema.fonte(Font.BOLD, rotulo.length() > 1 ? 12 : 17));
            Tema.textoCentralizado(g2, rotulo, 0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // Mensagem flutuante que aparece e some sozinha
    private class Aviso extends JComponent {
        private String mensagem = "";
        private Color cor = Tema.VERDE;
        private float opacidade = 0f;
        private Timer esconder;

        void mostrar(String texto, Color novaCor) {
            mensagem = texto;
            cor = novaCor;
            FontMetrics fm = getFontMetrics(Tema.fonte(Font.BOLD, 15));
            int w = fm.stringWidth(texto) + 44, h = 42;
            Container camada = getParent();
            int x = (camada.getWidth() - w) / 2;
            Point tab = SwingUtilities.convertPoint(tabuleiro, 0, 0, camada);
            setBounds(x, tab.y + 4, w, h);

            if (esconder != null) esconder.stop();
            animar(160, 0, t -> { opacidade = (float) t; repaint(); }, null);
            esconder = new Timer(1800, e -> animar(300, 0, t -> { opacidade = (float) (1 - t); repaint(); }, null));
            esconder.setRepeats(false);
            esconder.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (opacidade <= 0f) return;
            Graphics2D g2 = Tema.suave(g);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidade));
            g2.setColor(new Color(0x2B2740));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(cor);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, getHeight() - 2, getHeight() - 2);
            g2.fillOval(16, getHeight() / 2 - 4, 8, 8);
            g2.setColor(Tema.TEXTO);
            g2.setFont(Tema.fonte(Font.BOLD, 15));
            Tema.textoCentralizado(g2, mensagem, 12, 0, getWidth() - 12, getHeight());
            g2.dispose();
        }
    }
}
