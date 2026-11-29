package screens.atualizarVcabulario;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import screens.menuInicial.MenuInicial;

public class ObservadorDoBotaoVoltar implements ActionListener {
	private AtualizarVocabulario voltar;
	
	public ObservadorDoBotaoVoltar(AtualizarVocabulario voltar) {
		this.voltar = voltar;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		MenuInicial menuInicial = new MenuInicial();
		menuInicial.setVisible(true);
		if(voltar != null) {
			voltar.dispose();
		}
		
	}
	
	
}
