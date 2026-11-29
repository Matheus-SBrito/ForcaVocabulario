package screens.minhaConta;

import config.Central;
import config.Persistencia;
import config.tabelas_base.Usuario;
import screens.UtilScreens;
import screens.menuInicial.MenuInicial;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MinhaConta extends JFrame {

    private final Usuario usuario;

    private JTextField campoNome;
    private JPasswordField campoSenhaAtual;
    private JPasswordField campoNovaSenha;
    private JPasswordField campoConfirmarSenha;

    public MinhaConta() {
        usuario = Central.obterInstancia().getUsuarioLogado();

        inicializarJanela();
        criarComponentes();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Minha Conta");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
    }

    private void criarComponentes() {
        setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        topo.setBackground(UtilScreens.AMARELO_CLARO);
        topo.add(new JLabel("Jogo da Forca"));

        add(topo, BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setOpaque(false);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UtilScreens.AREIA);

        formulario.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UtilScreens.PRETO),
                new EmptyBorder(22, 30, 22, 30)
            )
        );

        GridBagConstraints g = new GridBagConstraints();

        g.insets = new Insets(7, 7, 7, 7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 1;

        JLabel titulo = new JLabel(
            "Minha Conta",
            SwingConstants.CENTER
        );

        titulo.setFont(
            new Font("Comic Sans MS", Font.BOLD, 28)
        );

        g.gridy = 0;
        formulario.add(titulo, g);

        if (usuario == null) {
            g.gridy = 1;

            formulario.add(
                new JLabel("Nenhum jogador está conectado."),
                g
            );

        } else {

            campoNome = new JTextField(
                usuario.getNomeDeUsuario(), 22
            );

            adicionarCampo(
                formulario, g, 1,
                "Nome de usuário:", campoNome
            );

            JTextField email = new JTextField(
                usuario.getEmail() == null
                    ? ""
                    : usuario.getEmail(),
                22
            );

            email.setEditable(false);

            adicionarCampo(
                formulario, g, 3,
                "E-mail (não editável):", email
            );

            campoSenhaAtual = new JPasswordField(22);

            adicionarCampo(
                formulario, g, 5,
                "Senha atual:", campoSenhaAtual
            );

            campoNovaSenha = new JPasswordField(22);

            adicionarCampo(
                formulario, g, 7,
                "Nova senha (deixe vazia para manter):",
                campoNovaSenha
            );

            campoConfirmarSenha = new JPasswordField(22);

            adicionarCampo(
                formulario, g, 9,
                "Confirme a nova senha:",
                campoConfirmarSenha
            );

            JButton salvar = new JButton("Salvar alterações");

            salvar.addActionListener(
                e -> salvarAlteracoes()
            );

            g.gridy = 11;
            formulario.add(salvar, g);
        }

        JButton voltar = new JButton("Voltar ao menu");

        voltar.addActionListener(
            e -> voltarMenu()
        );

        g.gridy = 12;
        formulario.add(voltar, g);

        conteudo.add(formulario);

        add(conteudo, BorderLayout.CENTER);
    }

    private void adicionarCampo(
        JPanel painel,
        GridBagConstraints g,
        int linha,
        String rotulo,
        JComponent campo
    ) {
        g.gridy = linha;
        painel.add(new JLabel(rotulo), g);

        g.gridy = linha + 1;
        painel.add(campo, g);
    }

    private void salvarAlteracoes() {

        String nome = campoNome.getText().trim();

        String atual = new String(
            campoSenhaAtual.getPassword()
        );

        String nova = new String(
            campoNovaSenha.getPassword()
        );

        String confirmar = new String(
            campoConfirmarSenha.getPassword()
        );

        if (nome.isEmpty()) {
            aviso("Informe um nome de usuário.");
            return;
        }

        if (usuario.getSenha() == null
                || !usuario.getSenha().equals(atual)) {

            aviso("Senha atual incorreta.");
            return;
        }

        if (!nova.isEmpty() || !confirmar.isEmpty()) {

            if (!nova.equals(confirmar)) {
                aviso("A confirmação da nova senha não confere.");
                return;
            }

            if (nova.length() < 4) {
                aviso("A nova senha deve ter pelo menos 4 caracteres.");
                return;
            }
        }

        Usuario outro = Central.obterInstancia()
            .recuperarJogadorPorNome(nome);

        if (outro != null
                && !outro.getEmail().equalsIgnoreCase(usuario.getEmail())) {

            aviso("Este nome de usuário já está em uso.");
            return;
        }

        String nomeAntigo = usuario.getNomeDeUsuario();
        String senhaAntiga = usuario.getSenha();

        try {

            usuario.setNomeDeUsuario(nome);

            if (!nova.isEmpty()) {
                usuario.setSenha(nova);
            }

            Central.obterInstancia().updateJogador(usuario);

            new Persistencia().salvarCentral(
                Central.obterInstancia()
            );

            campoSenhaAtual.setText("");
            campoNovaSenha.setText("");
            campoConfirmarSenha.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Dados atualizados com sucesso!"
            );

        } catch (Exception ex) {

            usuario.setNomeDeUsuario(nomeAntigo);
            usuario.setSenha(senhaAntiga);

            aviso("Não foi possível salvar: " + ex.getMessage());
        }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(
            this,
            mensagem,
            "Minha Conta",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private void voltarMenu() {
        dispose();
        MenuInicial.obterInstancia().setVisible(true);
    }
}