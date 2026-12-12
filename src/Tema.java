import javax.swing.*;
import java.awt.*;

// Identidade visual do jogo: cores, fontes e componentes reutilizados
// pela tela de login (UsuarioManager) e pela tela do jogo (TermoGUI).
public final class Tema {

    private Tema() { } // classe utilitária, não deve ser instanciada

    // Cores
    public static final Color FUNDO = new Color(0x1E1B2E);
    public static final Color SUPERFICIE = new Color(0x2B2740);
    public static final Color BORDA = new Color(0x433D5C);
    public static final Color VERDE = new Color(0x3AA394);
    public static final Color AMARELO = new Color(0xD3AD69);
    public static final Color CINZA = new Color(0x4C4757);
    public static final Color TEXTO = new Color(0xF4F1FA);
    public static final Color TEXTO_SUAVE = new Color(0xA9A3BF);
    public static final Color ERRO = new Color(0xFF7A7A);

    // Fontes
    public static Font fonte(int estilo, int tamanho) {
        return new Font("SansSerif", estilo, tamanho);
    }

    // Liga a suavização de bordas (antialiasing) para desenhos arredondados
    public static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    // Desenha um texto centralizado dentro de um retângulo
    public static void textoCentralizado(Graphics2D g2, String texto, int x, int y, int largura, int altura) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, x + (largura - fm.stringWidth(texto)) / 2,
            y + (altura - fm.getHeight()) / 2 + fm.getAscent());
    }

    // Botão com cantos arredondados e efeito ao passar o mouse
    public static class BotaoArredondado extends JButton {
        private Color cor;

        public BotaoArredondado(String texto, Color cor, Color corTexto) {
            super(texto);
            this.cor = cor;
            setForeground(corTexto);
            setFont(fonte(Font.BOLD, 15));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        public void setCor(Color cor) {
            this.cor = cor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            Color fundo = getModel().isPressed() ? cor.darker()
                        : getModel().isRollover() ? cor.brighter() : cor;
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Bloco colorido com uma letra, usado no logo
    public static class BlocoLetra extends JComponent {
        private final char letra;
        private final Color cor;
        private final int tamanho;

        public BlocoLetra(char letra, Color cor, int tamanho) {
            this.letra = letra;
            this.cor = cor;
            this.tamanho = tamanho;
            setPreferredSize(new Dimension(tamanho, tamanho));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            g2.setColor(cor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), tamanho / 5, tamanho / 5);
            g2.setColor(Color.WHITE);
            g2.setFont(fonte(Font.BOLD, tamanho / 2));
            textoCentralizado(g2, String.valueOf(letra), 0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // Logo "TERMO" montado com blocos coloridos
    public static JPanel logo(int tamanhoBloco) {
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, Math.max(3, tamanhoBloco / 8), 0));
        logo.setOpaque(false);
        Color[] cores = {VERDE, AMARELO, CINZA, VERDE, AMARELO};
        String letras = "TERMO";
        for (int i = 0; i < letras.length(); i++) {
            logo.add(new BlocoLetra(letras.charAt(i), cores[i], tamanhoBloco));
        }
        return logo;
    }

    // Painel com fundo arredondado
    public static class Cartao extends JPanel {
        private final int raio;
        private Color corFundo = SUPERFICIE;
        private Color corBorda = null;

        public Cartao(int raio) {
            this.raio = raio;
            setOpaque(false);
        }

        public void setCorFundo(Color c) { corFundo = c; repaint(); }
        public void setCorBorda(Color c) { corBorda = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suave(g);
            g2.setColor(corFundo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
            if (corBorda != null) {
                g2.setColor(corBorda);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
            }
            g2.dispose();
        }
    }

    // Texto centralizado usado nos cards
    public static JLabel texto(String s, int estilo, int tamanho, Color cor) {
        JLabel l = new JLabel(s);
        l.setFont(fonte(estilo, tamanho));
        l.setForeground(cor);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    // Cria uma janela no estilo do jogo: sem bordas do sistema e com cantos arredondados
    public static JDialog criarCard(Window dono, JComponent conteudo) {
        JDialog d = new JDialog(dono, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        Cartao card = new Cartao(22);
        card.setCorFundo(FUNDO);
        card.setCorBorda(BORDA);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        card.add(conteudo);
        d.setContentPane(card);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
            KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        try {
            d.setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, d.getWidth(), d.getHeight(), 22, 22));
        } catch (UnsupportedOperationException ignorado) {
            // alguns sistemas não permitem janelas com formato; fica retangular
        }
        d.setLocationRelativeTo(dono);
        return d;
    }

    // Pergunta de sim/não no estilo do jogo. Retorna true se o jogador confirmar.
    public static boolean confirmar(Window dono, String titulo, String mensagem, String textoSim, String textoNao) {
        boolean[] resposta = {false};
        JDialog[] ref = new JDialog[1];

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(texto(titulo, Font.BOLD, 22, TEXTO));
        p.add(Box.createVerticalStrut(8));
        p.add(texto(mensagem, Font.PLAIN, 15, TEXTO_SUAVE));
        p.add(Box.createVerticalStrut(22));

        JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
        botoes.setOpaque(false);
        BotaoArredondado nao = new BotaoArredondado(textoNao, SUPERFICIE, TEXTO);
        BotaoArredondado sim = new BotaoArredondado(textoSim, ERRO, Color.WHITE);
        for (BotaoArredondado b : new BotaoArredondado[]{nao, sim}) {
            b.setPreferredSize(new Dimension(150, 44));
            botoes.add(b);
        }
        nao.addActionListener(e -> ref[0].dispose());
        sim.addActionListener(e -> { resposta[0] = true; ref[0].dispose(); });
        p.add(botoes);

        ref[0] = criarCard(dono, p);
        ref[0].setVisible(true); // espera o jogador responder
        return resposta[0];
    }

    // Mensagem simples com um botão "OK" no estilo do jogo
    public static void mensagem(Window dono, String titulo, String texto, Color corTitulo) {
        JDialog[] ref = new JDialog[1];
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(texto(titulo, Font.BOLD, 22, corTitulo));
        p.add(Box.createVerticalStrut(8));
        p.add(texto(texto, Font.PLAIN, 15, TEXTO_SUAVE));
        p.add(Box.createVerticalStrut(22));
        BotaoArredondado ok = new BotaoArredondado("OK", VERDE, Color.WHITE);
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        ok.setPreferredSize(new Dimension(300, 44));
        ok.addActionListener(e -> ref[0].dispose());
        p.add(ok);
        ref[0] = criarCard(dono, p);
        ref[0].setVisible(true);
    }
}
