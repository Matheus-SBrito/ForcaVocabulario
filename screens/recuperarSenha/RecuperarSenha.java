package screens.recuperarSenha;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.security.SecureRandom;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import config.Central;
import config.EmailService;
import config.EmailService.ResultadoEnvio;
import config.Persistencia;
import config.tabelas_base.Usuario;
import screens.UtilScreens;
import screens.login.Login;

public class RecuperarSenha extends JFrame {

    private static final SecureRandom RANDOM = new SecureRandom();

    private JTextField inputEmail;
    private JTextField inputCodigo;
    private JPasswordField inputNovaSenha;
    private JPasswordField inputConfirmarSenha;

    private JButton btnEnviarCodigo;
    private JButton btnConfirmar;
    private JButton btnVoltar;

    private String codigoGerado;
    private String emailSolicitado;

    public RecuperarSenha() {
        configurarJanela();
        add(criarTitulo());
        iconeBonecoForca(0, 120);
        painelRecuperacao();
    }

    private void configurarJanela() {
        setTitle("Recuperar Senha");
        setLayout(null);
        setSize(UtilScreens.LARGURA_PADRAO, UtilScreens.ALTURA_PADRAO);
        UtilScreens.aoFechar(this, this::voltarAoLogin);
        setResizable(false);
        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
        setLocationRelativeTo(null);
    }

    private JLabel criarTitulo() {
        JLabel titulo = new JLabel("Jogo da Forca!!", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
        titulo.setBounds(0, 45, 800, 60);
        return titulo;
    }

    private void iconeBonecoForca(int posicaoX, int posicaoY) {
        java.net.URL urlImagem = getClass().getResource("/images/forcaBonecoCompleto.png");
        ImageIcon imagemOriginal = (urlImagem != null)
            ? new ImageIcon(urlImagem)
            : new ImageIcon("./images/forcaBonecoCompleto.png");

        Image ajusteImg = imagemOriginal.getImage().getScaledInstance(-1, 380, Image.SCALE_SMOOTH);
        ImageIcon imagemForca = new ImageIcon(ajusteImg);

        JLabel posicionamentoImg = new JLabel(imagemForca, SwingConstants.CENTER);
        posicionamentoImg.setBounds(posicaoX, posicaoY, imagemForca.getIconWidth(), imagemForca.getIconHeight());
        add(posicionamentoImg);
    }

    private void painelRecuperacao() {
        JPanel caixa = new JPanel(null);
        caixa.setBounds(235, 125, 340, 395);
        caixa.setBackground(UtilScreens.AREIA);
        caixa.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));

        JLabel tituloCaixa = new JLabel("Recuperar Senha", SwingConstants.CENTER);
        tituloCaixa.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        tituloCaixa.setBounds(0, 0, 340, 38);
        tituloCaixa.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
        caixa.add(tituloCaixa);

        JLabel lblOrientacao = new JLabel(
            "<html>Informe seu e-mail cadastrado para receber o código numérico e cadastrar uma nova senha.</html>"
        );
        lblOrientacao.setFont(new Font(Font.DIALOG, Font.ITALIC, 11));
        lblOrientacao.setBounds(12, 42, 316, 34);
        caixa.add(lblOrientacao);

        JLabel lblEmail = new JLabel("E-mail cadastrado:");
        lblEmail.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        lblEmail.setBounds(15, 82, 200, 16);
        caixa.add(lblEmail);

        inputEmail = new JTextField();
        inputEmail.setBounds(15, 100, 200, 24);
        caixa.add(inputEmail);

        btnEnviarCodigo = new JButton("Enviar código");
        btnEnviarCodigo.setFont(new Font(Font.DIALOG, Font.PLAIN, 11));
        btnEnviarCodigo.setBackground(Color.WHITE);
        btnEnviarCodigo.setBounds(220, 100, 105, 24);
        btnEnviarCodigo.addActionListener(e -> enviarCodigo());
        caixa.add(btnEnviarCodigo);

        JLabel lblCodigo = new JLabel("Código numérico recebido:");
        lblCodigo.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        lblCodigo.setBounds(15, 138, 250, 16);
        caixa.add(lblCodigo);

        inputCodigo = new JTextField();
        inputCodigo.setEnabled(false);
        inputCodigo.setBounds(15, 156, 310, 24);
        caixa.add(inputCodigo);

        JLabel lblNovaSenha = new JLabel("Nova senha:");
        lblNovaSenha.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        lblNovaSenha.setBounds(15, 192, 200, 16);
        caixa.add(lblNovaSenha);

        inputNovaSenha = new JPasswordField();
        inputNovaSenha.setEnabled(false);
        inputNovaSenha.setBounds(15, 210, 310, 24);
        caixa.add(inputNovaSenha);

        JLabel lblConfirmar = new JLabel("Confirmar nova senha:");
        lblConfirmar.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        lblConfirmar.setBounds(15, 246, 200, 16);
        caixa.add(lblConfirmar);

        inputConfirmarSenha = new JPasswordField();
        inputConfirmarSenha.setEnabled(false);
        inputConfirmarSenha.setBounds(15, 264, 310, 24);
        caixa.add(inputConfirmarSenha);

        btnConfirmar = new JButton("Salvar nova senha");
        btnConfirmar.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        btnConfirmar.setBackground(Color.WHITE);
        btnConfirmar.setEnabled(false);
        btnConfirmar.setBounds(15, 312, 165, 30);
        btnConfirmar.addActionListener(e -> redefinirSenha());
        caixa.add(btnConfirmar);

        btnVoltar = new JButton("Voltar ao Login");
        btnVoltar.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        btnVoltar.setBackground(Color.WHITE);
        btnVoltar.setBounds(195, 312, 130, 30);
        btnVoltar.addActionListener(e -> voltarAoLogin());
        caixa.add(btnVoltar);

        add(caixa);
    }

    private void enviarCodigo() {
        String email = inputEmail.getText().trim();
        if (email.isEmpty()) {
            aviso("Informe o e-mail cadastrado.");
            return;
        }

        Usuario usuario = Central.obterInstancia().recuperarJogadorPorEmail(email);
        if (usuario == null) {
            JOptionPane.showMessageDialog(
                this,
                "Nenhum usuário encontrado com esse e-mail.",
                "Recuperar Senha",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (usuario.isInativo()) {
            JOptionPane.showMessageDialog(
                this,
                "Esta conta está inativa e não pode recuperar a senha.",
                "Conta Inativa",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int numero = 100000 + RANDOM.nextInt(900000);
        codigoGerado = String.valueOf(numero);
        emailSolicitado = usuario.getEmail();

        String mensagemEmail = "Olá, " + usuario.getNomeDeUsuario() + "!\n\n"
            + "Você solicitou a redefinição de senha no Jogo da Forca.\n"
            + "Seu código numérico de confirmação é: " + codigoGerado + "\n\n"
            + "Informe este código na tela de cadastro de nova senha.";

        ResultadoEnvio envio = EmailService.enviarEmail(
            usuario.getEmail(),
            "Jogo da Forca - Código de Recuperação de Senha",
            mensagemEmail
        );

        inputCodigo.setEnabled(true);
        inputNovaSenha.setEnabled(true);
        inputConfirmarSenha.setEnabled(true);
        btnConfirmar.setEnabled(true);
        inputCodigo.requestFocusInWindow();

        String textoAviso = envio.isEnviadoViaSmtp()
            ? "Um código numérico de 6 dígitos foi enviado para " + usuario.getEmail() + "."
            : "E-mail registrado localmente (sem SMTP configurado).\n"
                + "Destinatário: " + usuario.getEmail() + "\n"
                + "Código numérico gerado: " + codigoGerado + "\n\n"
                + "(O conteúdo também foi salvo em emails_enviados.log.)";

        JOptionPane.showMessageDialog(
            this,
            textoAviso,
            "Código Enviado",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void redefinirSenha() {
        if (codigoGerado == null || emailSolicitado == null) {
            aviso("Solicite o envio do código primeiro.");
            return;
        }

        String codigoInformado = inputCodigo.getText().trim();
        String novaSenha = new String(inputNovaSenha.getPassword()).trim();
        String confirmar = new String(inputConfirmarSenha.getPassword()).trim();

        if (codigoInformado.isEmpty()) {
            aviso("Informe o código numérico recebido por e-mail.");
            return;
        }

        if (!codigoGerado.equals(codigoInformado)) {
            JOptionPane.showMessageDialog(
                this,
                "Código numérico incorreto. Verifique e tente novamente.",
                "Código Inválido",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (novaSenha.length() < 4) {
            aviso("A nova senha deve ter pelo menos 4 caracteres.");
            return;
        }

        if (!novaSenha.equals(confirmar)) {
            aviso("A confirmação da nova senha não confere.");
            return;
        }

        Central central = Central.obterInstancia();
        Usuario usuario = central.recuperarJogadorPorEmail(emailSolicitado);
        if (usuario == null) {
            aviso("Usuário não encontrado.");
            return;
        }

        try {
            usuario.setSenha(novaSenha);
            central.updateJogador(usuario);
            new Persistencia().salvarCentral(central);

            JOptionPane.showMessageDialog(
                this,
                "Senha redefinida com sucesso! Faça login com sua nova senha.",
                "Senha Atualizada",
                JOptionPane.INFORMATION_MESSAGE
            );
            voltarAoLogin();
        } catch (Exception ex) {
            aviso("Não foi possível atualizar a senha: " + ex.getMessage());
        }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Recuperar Senha", JOptionPane.WARNING_MESSAGE);
    }

    private void voltarAoLogin() {
        dispose();
        Login.obterInstancia();
    }
}
