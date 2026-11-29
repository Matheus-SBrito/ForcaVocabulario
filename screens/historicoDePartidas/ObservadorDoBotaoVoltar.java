package screens.historicoDePartidas;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import screens.menuInicial.MenuInicial;

public class ObservadorDoBotaoVoltar implements ActionListener {

    private JFrame historicoDePartidas;
    public ObservadorDoBotaoVoltar(JFrame historicoDePartidas) {
        this.historicoDePartidas = historicoDePartidas;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        MenuInicial.obterInstancia().setVisible(true);
        if (historicoDePartidas != null) {
            historicoDePartidas.dispose();
        }
    }
}