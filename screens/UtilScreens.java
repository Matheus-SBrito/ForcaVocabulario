package screens;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;

import screens.menuInicial.MenuInicial;

public class UtilScreens {
	
	public static final Color LARANJA = new Color(255, 145, 77);
	public static final Color LARANJA_CLARO = new Color(255, 190, 122);
	public static final Color AMARELO_CLARO = new Color(0xFFEFAA);
	public static final Color CINZA = new Color (200,200,200);
	public static final Color CINZA_CLARO = new Color (230,230,230);
	public static final Color BRANCO = new Color (255,255,255);
	public static final Color PRETO = new Color (0,0,0);
	public static final Color VERDE_CLARO = new Color (0x84A59D);
	public static final Color AREIA = new Color (0xF5F5DC);

	
	public static final int LARGURA_PADRAO = 800;
	public static final int ALTURA_PADRAO = 600;

	private UtilScreens() {};

	/**
	 * Comportamento do botão "X" para telas de entrada (tela inicial, login,
	 * cadastro do administrador e menu): apenas fecha a janela. Quando não restar
	 * nenhuma janela aberta, a JVM encerra sozinha. Nunca usa EXIT_ON_CLOSE.
	 */
	public static void aoFecharEncerrarJanela(JFrame tela) {
		tela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	}

	/**
	 * Comportamento do botão "X" para telas internas: em vez de encerrar o
	 * programa, executa a ação de retorno (ex.: voltar ao menu, voltar ao login).
	 */
	public static void aoFechar(JFrame tela, Runnable acao) {
		tela.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		tela.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				acao.run();
			}
		});
	}

	/** Atalho: o "X" da tela devolve o usuário ao menu inicial. */
	public static void aoFecharVoltarAoMenu(JFrame tela) {
		aoFechar(tela, () -> voltarAoMenu(tela));
	}

	/** Fecha a tela informada e reabre o menu inicial. */
	public static void voltarAoMenu(JFrame tela) {
		tela.dispose();
		MenuInicial menu = MenuInicial.obterInstancia();
		menu.atualizarParaUsuarioLogado();
		menu.setVisible(true);
	}
	
	
	
}
