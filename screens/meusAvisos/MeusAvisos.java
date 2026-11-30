package screens.meusAvisos;

import config.Central;
import config.Persistencia;
import config.tabelas_base.Aviso;
import config.tabelas_base.Usuario;
import screens.UtilScreens;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela do jogador para visualizar seus avisos (requisito 14).
 * Avisos ainda não vistos aparecem como "NOVO"; ao selecionar, são marcados como lidos.
 */
public class MeusAvisos extends JFrame {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Central central = Central.obterInstancia();
    private final Usuario usuario = central.getUsuarioLogado();
    private final List<Aviso> avisosExibidos = new ArrayList<>();

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextArea areaMensagem;
    private JLabel lblTituloAviso;

    /** Quantidade de avisos ainda não visualizados pelo usuário informado. */
    public static int contarNaoLidos(Central central, Usuario usuario) {
        int total = 0;
        if (central == null || usuario == null) {
            return 0;
        }
        for (Aviso a : central.copiaListaDeAvisos()) {
            if (a.destinaSeA(usuario) && !a.foiLidoPor(usuario)) {
                total++;
            }
        }
        return total;
    }

    public MeusAvisos() {
        inicializarJanela();
        criarComponentes();
        atualizarTabela();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Meus Avisos");
        setSize(940, 580);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Avisos"));
        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JLabel titulo = new JLabel("Meus Avisos", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        String[] colunas = {"SITUAÇÃO", "TÍTULO", "DATA DE ENVIO"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setBackground(new Color(250, 240, 190));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSelecionado();
            }
        });

        JPanel painelMensagem = new JPanel(new BorderLayout(5, 5));
        painelMensagem.setBackground(UtilScreens.AREIA);
        painelMensagem.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UtilScreens.PRETO),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        lblTituloAviso = new JLabel("Selecione um aviso para ler a mensagem.");
        lblTituloAviso.setFont(new Font("Arial", Font.BOLD, 14));
        painelMensagem.add(lblTituloAviso, BorderLayout.NORTH);
        areaMensagem = new JTextArea(5, 30);
        areaMensagem.setEditable(false);
        areaMensagem.setLineWrap(true);
        areaMensagem.setWrapStyleWord(true);
        areaMensagem.setBackground(UtilScreens.AREIA);
        painelMensagem.add(new JScrollPane(areaMensagem), BorderLayout.CENTER);

        JPanel bloco = new JPanel(new BorderLayout(8, 10));
        bloco.setOpaque(false);
        bloco.add(new JScrollPane(tabela), BorderLayout.CENTER);
        bloco.add(painelMensagem, BorderLayout.SOUTH);
        centro.add(bloco, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.setPreferredSize(new Dimension(160, 38));
        btnVoltar.addActionListener(e -> UtilScreens.voltarAoMenu(this));
        rodape.add(btnVoltar);
        add(rodape, BorderLayout.SOUTH);
    }

    private void atualizarTabela() {
        int selecionada = tabela.getSelectedRow();
        modeloTabela.setRowCount(0);
        avisosExibidos.clear();

        List<Aviso> todos = central.copiaListaDeAvisos();
        for (int i = todos.size() - 1; i >= 0; i--) {
            Aviso a = todos.get(i);
            if (!a.destinaSeA(usuario)) {
                continue;
            }
            avisosExibidos.add(a);
            modeloTabela.addRow(new Object[]{
                a.foiLidoPor(usuario) ? "Lido" : "NOVO",
                a.getTitulo(),
                a.getDataEnvio().format(FORMATO)
            });
        }

        if (selecionada >= 0 && selecionada < tabela.getRowCount()) {
            tabela.setRowSelectionInterval(selecionada, selecionada);
        }
    }

    private void mostrarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= avisosExibidos.size()) {
            return;
        }
        Aviso aviso = avisosExibidos.get(linha);
        lblTituloAviso.setText(aviso.getTitulo() + "  (" + aviso.getDataEnvio().format(FORMATO) + ")");
        areaMensagem.setText(aviso.getMensagem());
        areaMensagem.setCaretPosition(0);

        if (!aviso.foiLidoPor(usuario)) {
            aviso.marcarComoLidoPor(usuario);
            new Persistencia().salvarCentral(central);
            // Atualiza a coluna "Situação" sem perder a seleção.
            modeloTabela.setValueAt("Lido", linha, 0);
        }
    }
}
