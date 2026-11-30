package screens.enviarAviso;

import config.Central;
import config.Persistencia;
import config.tabelas_base.Aviso;
import config.tabelas_base.Jogador;
import config.tabelas_base.Usuario;
import screens.UtilScreens;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela do administrador para cadastrar e enviar avisos (requisito 13).
 */
public class EnviarAviso extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private JTextField campoTitulo;
    private JTextArea campoMensagem;
    private JRadioButton rbTodos;
    private JRadioButton rbEspecifico;
    private JComboBox<Usuario> comboJogadores;
    private DefaultTableModel modeloTabela;

    private final Central central = Central.obterInstancia();

    public EnviarAviso() {
        inicializarJanela();
        criarComponentes();
        atualizarTabela();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Enviar Avisos");
        setSize(980, 680);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Avisos (Administrador)"));
        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 25, 5, 25));

        JLabel titulo = new JLabel("Enviar Aviso aos Jogadores", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel corpo = new JPanel(new GridLayout(2, 1, 0, 10));
        corpo.setOpaque(false);
        corpo.add(criarFormulario());
        corpo.add(criarHistorico());
        centro.add(corpo, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.setPreferredSize(new Dimension(160, 38));
        btnVoltar.addActionListener(e -> UtilScreens.voltarAoMenu(this));
        rodape.add(btnVoltar);
        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UtilScreens.AREIA);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        form.add(new JLabel("Título:"), g);
        campoTitulo = new JTextField(30);
        g.gridx = 1; g.weightx = 1; g.gridwidth = 3;
        form.add(campoTitulo, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0; g.gridwidth = 1; g.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Mensagem:"), g);
        campoMensagem = new JTextArea(4, 30);
        campoMensagem.setLineWrap(true);
        campoMensagem.setWrapStyleWord(true);
        g.gridx = 1; g.weightx = 1; g.weighty = 1; g.gridwidth = 3; g.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(campoMensagem), g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0; g.weighty = 0; g.gridwidth = 1;
        g.fill = GridBagConstraints.HORIZONTAL; g.anchor = GridBagConstraints.WEST;
        form.add(new JLabel("Destinatário:"), g);

        rbTodos = new JRadioButton("Todos os jogadores", true);
        rbEspecifico = new JRadioButton("Jogador específico:");
        rbTodos.setOpaque(false);
        rbEspecifico.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbTodos);
        grupo.add(rbEspecifico);

        comboJogadores = new JComboBox<>();
        for (Usuario u : central.copiaListaDeJogadores()) {
            if (u instanceof Jogador && u.isAtivo()) {
                comboJogadores.addItem(u);
            }
        }
        comboJogadores.setEnabled(false);
        rbTodos.addActionListener(e -> comboJogadores.setEnabled(false));
        rbEspecifico.addActionListener(e -> comboJogadores.setEnabled(true));

        g.gridx = 1; g.weightx = 0;
        form.add(rbTodos, g);
        g.gridx = 2;
        form.add(rbEspecifico, g);
        g.gridx = 3; g.weightx = 1;
        form.add(comboJogadores, g);

        JButton btnEnviar = new JButton("Enviar aviso");
        btnEnviar.setPreferredSize(new Dimension(160, 34));
        btnEnviar.addActionListener(e -> enviar());
        g.gridx = 1; g.gridy = 3; g.gridwidth = 3; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.EAST;
        form.add(btnEnviar, g);

        return form;
    }

    private JPanel criarHistorico() {
        JPanel bloco = new JPanel(new BorderLayout(5, 6));
        bloco.setOpaque(false);

        JLabel sub = new JLabel("Avisos enviados", SwingConstants.CENTER);
        sub.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        bloco.add(sub, BorderLayout.NORTH);

        String[] colunas = {"TÍTULO", "DESTINATÁRIO", "DATA DE ENVIO", "STATUS", "VISTO EM"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setBackground(new Color(250, 240, 190));
        bloco.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return bloco;
    }

    private void enviar() {
        String titulo = campoTitulo.getText().trim();
        String mensagem = campoMensagem.getText().trim();

        if (titulo.isEmpty() || mensagem.isEmpty()) {
            aviso("Informe o título e a mensagem do aviso.");
            return;
        }

        String destino = null;
        if (rbEspecifico.isSelected()) {
            Usuario escolhido = (Usuario) comboJogadores.getSelectedItem();
            if (escolhido == null) {
                aviso("Selecione o jogador que receberá o aviso.");
                return;
            }
            destino = escolhido.getEmail();
        }

        central.adicionarAviso(new Aviso(titulo, mensagem, destino));
        new Persistencia().salvarCentral(central);

        campoTitulo.setText("");
        campoMensagem.setText("");
        atualizarTabela();
        JOptionPane.showMessageDialog(this, "Aviso enviado com sucesso!");
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Aviso> avisos = new ArrayList<>(central.copiaListaDeAvisos());

        for (int i = avisos.size() - 1; i >= 0; i--) {
            Aviso a = avisos.get(i);
            String destino;
            String status;
            String visto;

            if (a.isParaTodos()) {
                int total = 0;
                for (Usuario u : central.copiaListaDeJogadores()) {
                    if (a.destinaSeA(u)) {
                        total++;
                    }
                }
                int lidos = a.getLeiturasPorJogador().size();
                destino = "Todos os jogadores";
                status = lidos == 0 ? Aviso.STATUS_ENVIADO : lidos + " de " + total + " leram";
                visto = a.getDataVisualizacao() == null ? "-" : a.getDataVisualizacao().format(FORMATO);
            } else {
                Usuario u = central.recuperarJogadorPorEmail(a.getDestinatarioEmail());
                destino = u == null ? a.getDestinatarioEmail() : u.getNomeDeUsuario();
                status = a.getStatus();
                visto = a.getDataVisualizacao() == null ? "-" : a.getDataVisualizacao().format(FORMATO);
            }

            modeloTabela.addRow(new Object[]{
                a.getTitulo(), destino, a.getDataEnvio().format(FORMATO), status, visto
            });
        }
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Enviar Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
