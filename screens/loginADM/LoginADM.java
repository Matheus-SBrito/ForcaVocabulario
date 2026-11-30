package screens.loginADM;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
import config.Persistencia;
import config.tabelas_base.Administrador;
import screens.UtilScreens;
import screens.login.Login;
import screens.menuInicial.MenuInicial;
import screens.telaInicial.TelaInicial;

public class LoginADM extends JFrame {

	private static LoginADM INSTANCIA;
	private JTextField inputNomeDoUsuario;
	private JTextField inputEmailDoUsuario;
	private JPasswordField inputSenha;

	private LoginADM() {
		configuracao();
		add(tituloFrameLogin());
		iconeBonecoForca(0, 120);
		painelCaixaLogin();
		setVisible(true);
	}

	public static LoginADM obterInstancia() {
		if (INSTANCIA == null) {
			INSTANCIA = new LoginADM();
		} else {
			INSTANCIA.limparCampos();
			INSTANCIA.setVisible(true);
		}
		return INSTANCIA;
	}

	private void limparCampos() {
		if (inputNomeDoUsuario != null) {
			inputNomeDoUsuario.setText("");
		}
		if (inputEmailDoUsuario != null) {
			inputEmailDoUsuario.setText("");
		}
		if (inputSenha != null) {
			inputSenha.setText("");
		}
	}

	/*
	 * -------------------------------
	 *  Construção dos Observadores de
	 *      Cadastro do Administrador
	 * -------------------------------
	 */

	private class ObservadorBtnIniciar implements ActionListener {
		@Override
		public void actionPerformed(ActionEvent e) {
			String nome = inputNomeDoUsuario.getText().trim();
			String email = inputEmailDoUsuario.getText().trim();
			String senha = new String(inputSenha.getPassword()).trim();

			if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
				aviso("Preencha o nome de usuário, o e-mail e a senha.");
				return;
			}

			if (nome.contains("@")) {
				aviso("O nome de usuário não pode conter '@' (o login usa '@' para reconhecer e-mails).");
				return;
			}

			if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
				aviso("Digite um e-mail válido (exemplo: admin@dominio.com).");
				return;
			}

			if (senha.length() < 4) {
				aviso("A senha deve ter pelo menos 4 caracteres.");
				return;
			}

			Central central = Central.obterInstancia();
			if (central.temUsuariosCadastrados()) {
				JOptionPane.showMessageDialog(
					LoginADM.this,
					"Já existem usuários cadastrados. Faça login normalmente.",
					"Cadastro de Administrador",
					JOptionPane.INFORMATION_MESSAGE
				);
				dispose();
				Login.obterInstancia();
				return;
			}

			Administrador admin = new Administrador(nome, email, senha);
			central.registrarJogador(admin);
			new Persistencia().salvarCentral(central);
			central.setUsuarioLogado(admin);

			limparCampos();

			JOptionPane.showMessageDialog(
				LoginADM.this,
				"Administrador cadastrado com sucesso! Bem-vindo, " + admin.getNomeDeUsuario() + ".",
				"Cadastro Concluído",
				JOptionPane.INFORMATION_MESSAGE
			);

			MenuInicial.obterInstancia().atualizarParaUsuarioLogado();
			MenuInicial.obterInstancia().setVisible(true);
			dispose();
		}

		private void aviso(String mensagem) {
			JOptionPane.showMessageDialog(
				LoginADM.this,
				mensagem,
				"Cadastro do Administrador",
				JOptionPane.WARNING_MESSAGE
			);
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

	/*
	 * -------------------------------
	 *  Construção dos Componentes de
	 *            Design
	 * -------------------------------
	 */

	private JLabel tituloFrameLogin() {
		JLabel tituloForca = new JLabel("Jogo da Forca!!", SwingConstants.CENTER);
		tituloForca.setFont(new Font("Comic Sans MS", Font.BOLD, 40));
		tituloForca.setBounds(0, 60, 800, 60);
		return tituloForca;
	}

	private void configuracao() {
		setTitle("Cadastro do Administrador");
		setLayout(null);
		setSize(UtilScreens.LARGURA_PADRAO, UtilScreens.ALTURA_PADRAO);
		UtilScreens.aoFecharEncerrarJanela(this);
		setResizable(false);
		getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
		setLocationRelativeTo(null);
	}

	private void iconeBonecoForca(int posicaoX, int posicaoY) {
		java.net.URL urlImagem = getClass().getResource("/images/forcaBonecoCompleto.png");
		ImageIcon imagemOriginal = (urlImagem != null)
				? new ImageIcon(urlImagem)
				: new ImageIcon("./images/forcaBonecoCompleto.png");

		int alturaImg = 380;
		int larguraImg = -1;
		Image ajusteImg = imagemOriginal.getImage().getScaledInstance(
				larguraImg, alturaImg, Image.SCALE_SMOOTH);

		ImageIcon imagemForca = new ImageIcon(ajusteImg);

		JLabel posicionamentoImg = new JLabel(imagemForca, SwingConstants.CENTER);
		posicionamentoImg.setBounds(posicaoX, posicaoY, imagemForca.getIconWidth(), imagemForca.getIconHeight());
		add(posicionamentoImg);
	}

	private void painelCaixaLogin() {
		JPanel caixaLogin = new JPanel();
		caixaLogin.setLayout(null);
		caixaLogin.setBounds(245, 150, 300, 310);
		caixaLogin.setBackground(UtilScreens.AREIA);
		caixaLogin.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));

		caixaLogin.add(tituloCaixa());
		caixaLogin.add(mensagemOrientacao());
		caixaLogin.add(entradasCaixaLogin());

		add(caixaLogin);
	}

	private JLabel tituloCaixa() {
		JLabel textoLogin = new JLabel("Iniciando Banco de Dados", SwingConstants.CENTER);
		textoLogin.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
		textoLogin.setBounds(0, 0, 300, 40);
		textoLogin.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
		return textoLogin;
	}

	private JPanel mensagemOrientacao() {
		JPanel fundoOrientacao = new JPanel();
		fundoOrientacao.setLayout(null);
		fundoOrientacao.setBackground(UtilScreens.BRANCO);
		fundoOrientacao.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
		fundoOrientacao.setBounds(3, 46, 294, 72);

		JLabel orientacaoLogin = new JLabel(
			"<html>Não há usuários cadastrados no sistema. "
			+ "Cadastre o primeiro administrador (com username, e-mail e senha) "
			+ "para iniciar e gerenciar a plataforma.</html>");
		orientacaoLogin.setFont(new Font(Font.DIALOG, Font.ITALIC, 11));
		orientacaoLogin.setBounds(5, 2, 284, 68);

		fundoOrientacao.add(orientacaoLogin);
		return fundoOrientacao;
	}

	private JPanel entradasCaixaLogin() {
		JPanel margemInputs = new JPanel(null);
		margemInputs.setBackground(UtilScreens.AREIA);
		margemInputs.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
		margemInputs.setBounds(0, 125, 300, 185);

		JLabel nomeDoUsuario = new JLabel("Username: ", SwingConstants.LEFT);
		nomeDoUsuario.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
		nomeDoUsuario.setBounds(10, 10, 130, 15);

		inputNomeDoUsuario = new JTextField();
		inputNomeDoUsuario.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 12));
		inputNomeDoUsuario.setBounds(10, 30, 130, 22);

		JLabel emailUsuario = new JLabel("Email: ", SwingConstants.LEFT);
		emailUsuario.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
		emailUsuario.setBounds(160, 10, 130, 15);

		inputEmailDoUsuario = new JTextField();
		inputEmailDoUsuario.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 12));
		inputEmailDoUsuario.setBounds(160, 30, 130, 22);

		JLabel senha = new JLabel("Senha: ", SwingConstants.LEFT);
		senha.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
		senha.setBounds(10, 65, 100, 15);

		inputSenha = new JPasswordField();
		inputSenha.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 12));
		inputSenha.setBounds(10, 85, 280, 22);

		JButton botaoEntrar = new JButton("Iniciar");
		botaoEntrar.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
		botaoEntrar.setBackground(Color.WHITE);
		botaoEntrar.setBounds(20, 130, 100, 26);
		botaoEntrar.addActionListener(new ObservadorBtnIniciar());

		JButton botaoCancelar = new JButton("Cancelar");
		botaoCancelar.setFont(new Font(Font.DIALOG, Font.PLAIN, 14));
		botaoCancelar.setBackground(Color.WHITE);
		botaoCancelar.setBounds(180, 130, 100, 26);
		botaoCancelar.addActionListener(new ObservadorBtnCancelar());

		margemInputs.add(nomeDoUsuario);
		margemInputs.add(inputNomeDoUsuario);
		margemInputs.add(emailUsuario);
		margemInputs.add(inputEmailDoUsuario);
		margemInputs.add(senha);
		margemInputs.add(inputSenha);
		margemInputs.add(botaoEntrar);
		margemInputs.add(botaoCancelar);

		return margemInputs;
	}

	public static void main(String[] args) {
		new Persistencia().recuperarCentral();
		LoginADM.obterInstancia();
	}
}
