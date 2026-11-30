package screens.login;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import config.Central;
import config.Persistencia;
import config.tabelas_base.*;
import screens.UtilScreens;
import screens.cadastrarJogador.CadastrarJogador;
import screens.menuInicial.MenuInicial;
import screens.recuperarSenha.RecuperarSenha;
import screens.telaInicial.TelaInicial;

// Utilização do padrão Singleton
public class Login extends JFrame {

    private static Login INSTANCIA;
    private JTextField inputUsername;
    private JPasswordField inputSenha;

    private Login() {
        configuracao();
        add(tituloFrameLogin());
        iconeBonecoForca(0, 120);
        painelCaixaLogin();
        setVisible(true);
    }

    public static Login obterInstancia() {
        if (INSTANCIA == null) {
            INSTANCIA = new Login();
        } else {
            INSTANCIA.limparCampos();
            INSTANCIA.setVisible(true);
        }
        return INSTANCIA;
    }

    private void limparCampos() {
        if (inputUsername != null) {
            inputUsername.setText("");
        }
        if (inputSenha != null) {
            inputSenha.setText("");
        }
    }

    /*
     * -------------------------------
     * Construção dos Observadores de
     * Login
     * -------------------------------
     */

    private class ObservadorBtnEntrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {

            String username = inputUsername.getText().trim();
            String senha = new String(inputSenha.getPassword()).trim();

            if (username.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(
                    Login.this,
                    "Os campos 'Username/Email' e 'Senha' são obrigatórios",
                    "Campos Obrigatórios",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Verificação de Login
            Usuario usuario = Central.obterInstancia().recuperarJogador(username);

            if (usuario == null || usuario.getSenha() == null
                    || !usuario.getSenha().equals(senha)) {

                JOptionPane.showMessageDialog(
                    Login.this,
                    "Usuário/e-mail ou senha incorretos",
                    "Falha no Login",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (usuario.isInativo()) {
                JOptionPane.showMessageDialog(
                    Login.this,
                    "Esta conta está inativa e não pode realizar login.",
                    "Conta Inativa",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Define o usuário que realizou o login e atualiza a tela inicial do perfil
            Central.obterInstancia().setUsuarioLogado(usuario);

            inputSenha.setText("");

            MenuInicial menu = MenuInicial.obterInstancia();
            menu.atualizarParaUsuarioLogado();
            menu.setVisible(true);
            dispose();
        }
    }

    private class ObservadorBtnCancelar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            limparCampos();
            new TelaInicial().setVisible(true);
            dispose();
        }
    }

    private class ObservadorBtnCadastrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            limparCampos();
            new CadastrarJogador(true).setVisible(true);
            dispose();
        }
    }

    private class ObservadorBtnRecuperarSenha implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            limparCampos();
            new RecuperarSenha().setVisible(true);
            dispose();
        }
    }

    /*
     * -------------------------------
     * Construção dos Componentes de
     * Design
     * -------------------------------
     */

    private JLabel tituloFrameLogin() {

        JLabel tituloForca = new JLabel(
            "Jogo da Forca!!",
            SwingConstants.CENTER
        );

        tituloForca.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        tituloForca.setBounds(0, 60, 800, 60);

        return tituloForca;
    }

    private void configuracao() {

        setTitle("Login");
        setLayout(null);
        setSize(UtilScreens.LARGURA_PADRAO, UtilScreens.ALTURA_PADRAO);
        UtilScreens.aoFecharEncerrarJanela(this);
        setResizable(false);

        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
        setLocationRelativeTo(null);
    }

    private void iconeBonecoForca(int posicaoX, int posicaoY) {

        java.net.URL urlImagem = getClass().getResource(
            "/images/forcaBonecoCompleto.png"
        );

        ImageIcon imagemOriginal = (urlImagem != null)
            ? new ImageIcon(urlImagem)
            : new ImageIcon("./images/forcaBonecoCompleto.png");

        int alturaImg = 380;
        int larguraImg = -1;

        Image ajusteImg = imagemOriginal.getImage().getScaledInstance(
            larguraImg,
            alturaImg,
            Image.SCALE_SMOOTH
        );

        ImageIcon imagemForca = new ImageIcon(ajusteImg);

        JLabel posicionamentoImg = new JLabel(
            imagemForca,
            SwingConstants.CENTER
        );

        posicionamentoImg.setBounds(
            posicaoX,
            posicaoY,
            imagemForca.getIconWidth(),
            imagemForca.getIconHeight()
        );

        add(posicionamentoImg);
    }

    private void painelCaixaLogin() {

        JPanel caixaLogin = new JPanel();

        caixaLogin.setLayout(null);
        caixaLogin.setBounds(245, 145, 300, 345);
        caixaLogin.setBackground(UtilScreens.AREIA);

        caixaLogin.setBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO)
        );

        caixaLogin.add(tituloCaixa());
        caixaLogin.add(mensagemOrientacao());
        caixaLogin.add(entradasCaixaLogin());

        add(caixaLogin);
    }

    private JLabel tituloCaixa() {

        JLabel textoLogin = new JLabel(
            "Login",
            SwingConstants.CENTER
        );

        textoLogin.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        textoLogin.setBounds(0, 0, 300, 40);

        textoLogin.setBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO)
        );

        return textoLogin;
    }

    private JPanel mensagemOrientacao() {

        JPanel fundoOrientacao = new JPanel();

        fundoOrientacao.setLayout(null);
        fundoOrientacao.setBackground(UtilScreens.BRANCO);

        fundoOrientacao.setBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO)
        );

        fundoOrientacao.setBounds(3, 46, 294, 52);

        JLabel orientacaoLogin = new JLabel(
            "<html>O campo 'username' aceita duas formas de entrada: " +
            "o 'e-mail' cadastrado ou o 'nome de usuário'.</html>"
        );

        orientacaoLogin.setFont(
            new Font(Font.DIALOG, Font.ITALIC, 12)
        );

        orientacaoLogin.setBounds(5, 0, 286, 52);

        fundoOrientacao.add(orientacaoLogin);

        return fundoOrientacao;
    }

    private JPanel entradasCaixaLogin() {

        JPanel margemInputs = new JPanel(null);

        margemInputs.setBackground(UtilScreens.AREIA);

        margemInputs.setBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO)
        );

        margemInputs.setBounds(0, 105, 300, 240);

        JLabel nomeUsuarioOuEmail = new JLabel(
            "Username/Email: ",
            SwingConstants.LEFT
        );

        nomeUsuarioOuEmail.setFont(
            new Font(Font.DIALOG, Font.BOLD, 13)
        );

        nomeUsuarioOuEmail.setBounds(10, 10, 200, 15);

        inputUsername = new JTextField();
        inputUsername.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 12));
        inputUsername.setBounds(10, 30, 280, 22);

        JLabel senha = new JLabel(
            "Senha: ",
            SwingConstants.LEFT
        );

        senha.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
        senha.setBounds(10, 62, 100, 15);

        inputSenha = new JPasswordField();
        inputSenha.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 12));
        inputSenha.setBounds(10, 82, 280, 22);

        JButton botaoEntrar = new JButton("Entrar");
        botaoEntrar.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        botaoEntrar.setBackground(Color.WHITE);
        botaoEntrar.setBounds(20, 122, 105, 26);
        botaoEntrar.addActionListener(new ObservadorBtnEntrar());

        JButton botaoCancelar = new JButton("Cancelar");
        botaoCancelar.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
        botaoCancelar.setBackground(Color.WHITE);
        botaoCancelar.setBounds(175, 122, 105, 26);
        botaoCancelar.addActionListener(new ObservadorBtnCancelar());

        JButton botaoCadastrar = new JButton("Cadastrar novo jogador");
        botaoCadastrar.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        botaoCadastrar.setBackground(Color.WHITE);
        botaoCadastrar.setBounds(20, 162, 260, 26);
        botaoCadastrar.addActionListener(new ObservadorBtnCadastrar());

        JButton botaoRecuperarSenha = new JButton("Esqueci minha senha");
        botaoRecuperarSenha.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        botaoRecuperarSenha.setBackground(Color.WHITE);
        botaoRecuperarSenha.setBounds(20, 198, 260, 26);
        botaoRecuperarSenha.addActionListener(new ObservadorBtnRecuperarSenha());

        margemInputs.add(nomeUsuarioOuEmail);
        margemInputs.add(inputUsername);
        margemInputs.add(senha);
        margemInputs.add(inputSenha);
        margemInputs.add(botaoEntrar);
        margemInputs.add(botaoCancelar);
        margemInputs.add(botaoCadastrar);
        margemInputs.add(botaoRecuperarSenha);

        return margemInputs;
    }

    // Teste e Visualização da Tela Individualmente
    public static void main(String[] args) {
        new Persistencia().recuperarCentral();
        Login.obterInstancia();
    }
}
