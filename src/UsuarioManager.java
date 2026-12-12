import java.io.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import java.awt.*;

// Classe responsável pela gestão de usuários
public class UsuarioManager {
    private Map<String, String> usuarios = new HashMap<>();
    private final String ARQUIVO_USUARIOS = Armazenamento.arquivoUsuarios(); // dados/usuarios.txt

    public UsuarioManager() {
        carregarUsuarios();
    }

    // Carrega os usuários do arquivo
    private void carregarUsuarios() {
        File file = new File(ARQUIVO_USUARIOS);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 2) {
                    usuarios.put(partes[0], partes[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar usuários: " + e.getMessage());
        }
    }

    // Salva os usuários no arquivo
    public void salvarUsuarios() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_USUARIOS))) {
            for (Map.Entry<String, String> entry : usuarios.entrySet()) {
                writer.write(entry.getKey() + ";" + entry.getValue() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ===================== TELA DE LOGIN / CADASTRO =====================

    // Cores vindas do tema visual compartilhado (Tema.java)
    private static final Color FUNDO = Tema.FUNDO;
    private static final Color CAMPO = Tema.SUPERFICIE;
    private static final Color BORDA = Tema.BORDA;
    private static final Color VERDE = Tema.VERDE;
    private static final Color TEXTO = Tema.TEXTO;
    private static final Color TEXTO_SUAVE = Tema.TEXTO_SUAVE;
    private static final Color ERRO = Tema.ERRO;

    // Faz o login ou cadastro do usuário
    public String loginOuCadastrar(JFrame parent) {
        final String[] usuarioRetornado = {null};

        JDialog dialog = new JDialog(parent, "TERMO · Entrar", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        // Quando o usuário fecha no X
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                usuarioRetornado[0] = null;
            }
        });

        // Painel principal
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(32, 36, 28, 36));

        // Logo: as letras do TERMO como blocos coloridos do jogo
        JPanel logo = Tema.logo(48);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel titulo = new JLabel("Bem-vindo(a)!");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Entre com sua conta ou crie uma nova.");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campos com cantos arredondados e texto de exemplo
        CampoTexto campoUsuario = new CampoTexto("Seu nome de usuário");
        CampoSenha campoSenha = new CampoSenha("Sua senha");

        JCheckBox mostrarSenha = new JCheckBox("Mostrar senha");
        mostrarSenha.setOpaque(false);
        mostrarSenha.setForeground(TEXTO_SUAVE);
        mostrarSenha.setFont(new Font("SansSerif", Font.PLAIN, 13));
        mostrarSenha.setFocusPainted(false);
        mostrarSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        mostrarSenha.addActionListener(e ->
            campoSenha.setEchoChar(mostrarSenha.isSelected() ? (char) 0 : '•'));

        // Mensagem de erro ou sucesso exibida na própria tela
        JLabel mensagem = new JLabel(" ");
        mensagem.setFont(new Font("SansSerif", Font.PLAIN, 13));
        mensagem.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Botões
        Tema.BotaoArredondado btnConfirmar = new Tema.BotaoArredondado("Entrar / Cadastrar", VERDE, Color.WHITE);
        Tema.BotaoArredondado btnCancelar = new Tema.BotaoArredondado("Sair", CAMPO, TEXTO_SUAVE);
        for (JButton b : new JButton[]{btnConfirmar, btnCancelar}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.setPreferredSize(new Dimension(320, 46));
        }
        btnConfirmar.setFocusable(true);
        dialog.getRootPane().setDefaultButton(btnConfirmar); // Enter confirma

        JLabel dica = new JLabel("Usuário novo? É só digitar um nome e uma senha.");
        dica.setFont(new Font("SansSerif", Font.PLAIN, 12));
        dica.setForeground(TEXTO_SUAVE);
        dica.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Montagem do formulário
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setOpaque(false);
        formulario.setAlignmentX(Component.CENTER_ALIGNMENT);
        formulario.add(rotulo("Usuário"));
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoUsuario);
        formulario.add(Box.createVerticalStrut(16));
        formulario.add(rotulo("Senha"));
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campoSenha);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(mostrarSenha);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(mensagem);
        formulario.add(Box.createVerticalStrut(12));
        formulario.add(btnConfirmar);
        formulario.add(Box.createVerticalStrut(10));
        formulario.add(btnCancelar);

        painel.add(logo);
        painel.add(Box.createVerticalStrut(22));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(6));
        painel.add(subtitulo);
        painel.add(Box.createVerticalStrut(26));
        painel.add(formulario);
        painel.add(Box.createVerticalStrut(18));
        painel.add(dica);

        dialog.setContentPane(painel);

        // Ação ao confirmar o login/cadastro
        Runnable acaoConfirmar = () -> {
            String usuario = campoUsuario.getText().trim();
            String senha = new String(campoSenha.getPassword());

            if (usuario.isEmpty() || senha.isEmpty()) {
                mostrarMensagem(mensagem, "Preencha o usuário e a senha.", ERRO);
                return;
            }

            if (usuarios.containsKey(usuario)) {
                if (usuarios.get(usuario).equals(senha)) {
                    usuarioRetornado[0] = usuario;
                    dialog.dispose();
                } else {
                    mostrarMensagem(mensagem, "Senha incorreta. Tente de novo.", ERRO);
                    campoSenha.setText("");
                    campoSenha.requestFocusInWindow();
                }
            } else {
                usuarios.put(usuario, senha);
                salvarUsuarios();
                mostrarMensagem(mensagem, "Conta criada! Agora digite a senha para entrar.", VERDE);
                campoSenha.setText("");
                campoSenha.requestFocusInWindow();
            }
        };

        btnConfirmar.addActionListener(e -> acaoConfirmar.run());
        campoUsuario.addActionListener(e -> acaoConfirmar.run());
        campoSenha.addActionListener(e -> acaoConfirmar.run());

        // Ação botão sair
        btnCancelar.addActionListener(e -> {
            usuarioRetornado[0] = null;
            dialog.dispose();
        });

        dialog.pack();
        dialog.setSize(new Dimension(420, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true); // exibe a janela

        return usuarioRetornado[0]; // retorna o login feito ou null se cancelado
    }

    // Rótulo acima de cada campo
    private static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // Exibe uma mensagem colorida abaixo dos campos
    private static void mostrarMensagem(JLabel label, String texto, Color cor) {
        label.setText(texto);
        label.setForeground(cor);
    }

    // Desenha o fundo arredondado de um campo e o texto de exemplo quando está vazio
    private static void pintarCampo(Graphics g, JComponent c, boolean vazio, String exemplo) {
        Graphics2D g2 = Tema.suave(g);
        g2.setColor(CAMPO);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
        g2.setColor(c.hasFocus() ? VERDE : BORDA);
        g2.setStroke(new BasicStroke(c.hasFocus() ? 2f : 1.2f));
        g2.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, 14, 14);
        if (vazio && exemplo != null) {
            g2.setColor(TEXTO_SUAVE);
            g2.setFont(c.getFont());
            FontMetrics fm = g2.getFontMetrics();
            int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(exemplo, 14, y);
        }
        g2.dispose();
    }

    // Configurações comuns dos campos de texto
    private static void estilizarCampo(javax.swing.text.JTextComponent campo) {
        campo.setOpaque(false);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        campo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        campo.setPreferredSize(new Dimension(320, 46));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { campo.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { campo.repaint(); }
        });
    }

    // Campo de texto arredondado com texto de exemplo
    private static class CampoTexto extends JTextField {
        private final String exemplo;
        CampoTexto(String exemplo) {
            this.exemplo = exemplo;
            estilizarCampo(this);
        }
        @Override
        protected void paintComponent(Graphics g) {
            pintarCampo(g, this, getText().isEmpty(), exemplo);
            super.paintComponent(g);
        }
    }

    // Campo de senha arredondado com texto de exemplo
    private static class CampoSenha extends JPasswordField {
        private final String exemplo;
        CampoSenha(String exemplo) {
            this.exemplo = exemplo;
            setEchoChar('•');
            estilizarCampo(this);
        }
        @Override
        protected void paintComponent(Graphics g) {
            pintarCampo(g, this, getPassword().length == 0, exemplo);
            super.paintComponent(g);
        }
    }

}
