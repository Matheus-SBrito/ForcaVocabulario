package screens.detalharJogador;

import config.Central;
import config.Persistencia;
import config.tabelas_base.Usuario;
import screens.UtilScreens;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Perfil detalhado de um jogador (requisito 12 - somente administrador).
 * Permite editar os dados cadastrais e inativar/reativar a conta.
 * As partidas do jogador nunca são apagadas.
 */
public class DetalharJogador extends JDialog {

    private final Usuario jogador;
    private boolean alterado = false;

    private JTextField campoNome;
    private JTextField campoEmail;
    private JPasswordField campoNovaSenha;
    private JLabel lblSituacao;
    private JButton btnInativar;

    public DetalharJogador(Window dono, Usuario jogador) {
        super(dono, "Jogo da Forca - Perfil do Jogador", ModalityType.APPLICATION_MODAL);
        this.jogador = jogador;

        setSize(520, 560);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(dono);
        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
        setLayout(new BorderLayout(10, 10));

        criarComponentes();
        atualizarSituacao();
    }

    /** Indica se algum dado foi salvo (para a tela anterior se atualizar). */
    public boolean foiAlterado() {
        return alterado;
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Administração de Jogadores"));
        add(topo, BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setOpaque(false);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UtilScreens.AREIA);
        formulario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO),
            new EmptyBorder(18, 30, 18, 30)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 1;

        JLabel titulo = new JLabel("Perfil do Jogador", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        g.gridy = 0;
        formulario.add(titulo, g);

        lblSituacao = new JLabel("", SwingConstants.CENTER);
        lblSituacao.setFont(new Font("Arial", Font.BOLD, 14));
        g.gridy = 1;
        formulario.add(lblSituacao, g);

        campoNome = new JTextField(jogador.getNomeDeUsuario(), 22);
        adicionarCampo(formulario, g, 2, "Nome de usuário (login):", campoNome);

        campoEmail = new JTextField(jogador.getEmail() == null ? "" : jogador.getEmail(), 22);
        adicionarCampo(formulario, g, 4, "E-mail:", campoEmail);

        campoNovaSenha = new JPasswordField(22);
        adicionarCampo(formulario, g, 6, "Nova senha (deixe vazia para manter):", campoNovaSenha);

        JButton btnSalvar = new JButton("Salvar alterações");
        btnSalvar.addActionListener(e -> salvar());
        g.gridy = 8;
        formulario.add(btnSalvar, g);

        btnInativar = new JButton();
        btnInativar.addActionListener(e -> alternarSituacao());
        g.gridy = 9;
        formulario.add(btnInativar, g);

        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());
        g.gridy = 10;
        formulario.add(btnFechar, g);

        conteudo.add(formulario);
        add(conteudo, BorderLayout.CENTER);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints g, int linha, String rotulo, JComponent campo) {
        g.gridy = linha;
        painel.add(new JLabel(rotulo), g);
        g.gridy = linha + 1;
        painel.add(campo, g);
    }

    private void atualizarSituacao() {
        boolean ativo = jogador.isAtivo();
        lblSituacao.setText("Situação da conta: " + (ativo ? "ATIVA" : "INATIVA"));
        lblSituacao.setForeground(ativo ? new Color(0x2E7D32) : new Color(0xB71C1C));
        btnInativar.setText(ativo ? "Inativar conta" : "Reativar conta");
    }

    private void salvar() {
        String nome = campoNome.getText().trim();
        String email = campoEmail.getText().trim();
        String novaSenha = new String(campoNovaSenha.getPassword()).trim();
        Central central = Central.obterInstancia();

        if (nome.isEmpty() || email.isEmpty()) {
            aviso("Informe o nome de usuário e o e-mail.");
            return;
        }
        if (nome.contains("@")) {
            aviso("O nome de usuário não pode conter '@' (o login usa '@' para reconhecer e-mails).");
            return;
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            aviso("Digite um e-mail válido (exemplo: nome@dominio.com).");
            return;
        }
        if (!novaSenha.isEmpty() && novaSenha.length() < 4) {
            aviso("A nova senha deve ter pelo menos 4 caracteres.");
            return;
        }

        for (Usuario outro : central.copiaListaDeJogadores()) {
            if (outro == null || outro == jogador) {
                continue;
            }
            if (outro.getEmail() != null && outro.getEmail().trim().equalsIgnoreCase(email)) {
                aviso("Já existe outro usuário com esse e-mail.");
                return;
            }
            if (jogador.isAtivo() && outro.isAtivo() && outro.getNomeDeUsuario() != null
                    && outro.getNomeDeUsuario().trim().equalsIgnoreCase(nome)) {
                aviso("Já existe outro usuário ativo com esse nome.");
                return;
            }
        }

        jogador.setNomeDeUsuario(nome);
        jogador.setEmail(email);
        if (!novaSenha.isEmpty()) {
            jogador.setSenha(novaSenha);
        }
        new Persistencia().salvarCentral(central);
        alterado = true;
        campoNovaSenha.setText("");
        JOptionPane.showMessageDialog(this, "Dados do jogador atualizados com sucesso!");
    }

    private void alternarSituacao() {
        Central central = Central.obterInstancia();

        if (jogador.isAtivo()) {
            int opc = JOptionPane.showConfirmDialog(
                this,
                "Inativar a conta de \"" + jogador.getNomeDeUsuario() + "\"?\n\n"
                    + "O jogador não poderá mais fazer login nem iniciar partidas.\n"
                    + "O login ficará livre para novos cadastros e o histórico e os\n"
                    + "ranques das partidas já realizadas serão mantidos.",
                "Confirmar inativação",
                JOptionPane.YES_NO_OPTION
            );
            if (opc != JOptionPane.YES_OPTION) {
                return;
            }
            jogador.setAtivo(false);
        } else {
            if (!central.loginDisponivel(jogador.getNomeDeUsuario())) {
                aviso("Não é possível reativar: o login \"" + jogador.getNomeDeUsuario()
                    + "\" já está em uso por outra conta ativa.");
                return;
            }
            jogador.setAtivo(true);
        }

        new Persistencia().salvarCentral(central);
        alterado = true;
        atualizarSituacao();
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Perfil do Jogador", JOptionPane.WARNING_MESSAGE);
    }
}
