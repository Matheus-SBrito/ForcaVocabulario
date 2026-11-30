package screens.menuInicial;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import config.Central;
import config.tabelas_base.Administrador;
import screens.cadastrarJogador.CadastrarJogador;

public class ObservadorDoBotaoCadrastarJogador implements ActionListener {

	private JFrame menuInicial;

	public ObservadorDoBotaoCadrastarJogador(JFrame menuInicial) {
		this.menuInicial = menuInicial;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (!(Central.obterInstancia().getUsuarioLogado() instanceof Administrador)) {
			JOptionPane.showMessageDialog(
				menuInicial,
				"Apenas o administrador pode cadastrar jogadores por este menu.",
				"Acesso Restrito",
				JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		CadastrarJogador telaCadastrarJogador = new CadastrarJogador(false);
		telaCadastrarJogador.setVisible(true);

		if (menuInicial != null) {
			menuInicial.dispose();
		}
	}
}
