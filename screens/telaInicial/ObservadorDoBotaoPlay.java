package screens.telaInicial;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;

import config.Central;
import screens.login.Login;
import screens.loginADM.LoginADM;

public class ObservadorDoBotaoPlay implements ActionListener {
    private JFrame telaInicial;

    public ObservadorDoBotaoPlay(JFrame telaInicial) {
        this.telaInicial = telaInicial;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!Central.obterInstancia().temUsuariosCadastrados()) {
            LoginADM.obterInstancia();
        } else {
            Login.obterInstancia();
        }

        if (telaInicial != null) {
            telaInicial.dispose();
        }
    }
}
