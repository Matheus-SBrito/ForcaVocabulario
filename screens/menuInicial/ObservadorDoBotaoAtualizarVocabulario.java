package screens.menuInicial;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import config.Central;
import config.tabelas_base.Administrador;
import screens.atualizarVcabulario.AtualizarVocabulario;

public class ObservadorDoBotaoAtualizarVocabulario implements ActionListener {

    private JFrame menuInicial;

    public ObservadorDoBotaoAtualizarVocabulario(JFrame menuInicial) {
        this.menuInicial = menuInicial;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(Central.obterInstancia().getUsuarioLogado() instanceof Administrador)) {
            JOptionPane.showMessageDialog(
                menuInicial,
                "Apenas o administrador pode acessar a atualização de vocabulário.",
                "Acesso Restrito",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        AtualizarVocabulario tela = new AtualizarVocabulario();
        if (tela.isAcessoPermitido()) {
            tela.setVisible(true);
            if (menuInicial != null) {
                menuInicial.dispose();
            }
        }
    }
}
