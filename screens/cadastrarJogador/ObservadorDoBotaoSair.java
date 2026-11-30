package screens.cadastrarJogador;

import java.awt.event.*;
import javax.swing.JFrame;

import screens.login.Login;
import screens.menuInicial.MenuInicial;

public class ObservadorDoBotaoSair implements ActionListener {
	private JFrame cadastrarJogador;
	private boolean voltarParaLogin;

	public ObservadorDoBotaoSair(JFrame cadastrarJogador) {
		this(cadastrarJogador, false);
	}

	public ObservadorDoBotaoSair(JFrame cadastrarJogador, boolean voltarParaLogin) {
		this.cadastrarJogador = cadastrarJogador;
		this.voltarParaLogin = voltarParaLogin;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (voltarParaLogin) {
			Login.obterInstancia();
		} else {
			MenuInicial.obterInstancia().atualizarParaUsuarioLogado();
			MenuInicial.obterInstancia().setVisible(true);
		}

		if (cadastrarJogador != null) {
			cadastrarJogador.dispose();
		}
	}
}
