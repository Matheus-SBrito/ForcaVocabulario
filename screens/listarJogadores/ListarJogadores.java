package screens.listarJogadores;

import screens.UtilScreens;
import config.Central;
import config.RankingService;
import config.RankingService.LinhaRanking;
import config.tabelas_base.Administrador;
import config.tabelas_base.Jogador;
import screens.detalharJogador.DetalharJogador;
import config.tabelas_base.Usuario;
import screens.menuInicial.MenuInicial;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ListarJogadores extends JFrame {

    private JTextField campoBuscaNome;
    private JButton btnLimpar;
    private JButton btnVoltar;
    private JTable tabelaJogadores;
    private DefaultTableModel modeloTabela;

    private final Central central;
    private List<LinhaRanking> rankingSolo;
    private List<LinhaRanking> rankingCompetitivo;
    private final List<Usuario> jogadoresExibidos = new ArrayList<>();
    private JButton btnDetalhar;

    public ListarJogadores() {
        this.central = Central.obterInstancia();
        inicializarJanela();
        criarComponentes();
        atualizarTabela();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Lista de Jogadores");
        setSize(940, 580);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Jogadores Cadastrados"));
        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JLabel titulo = new JLabel("Jogadores Cadastrados", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel barraBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        barraBusca.setOpaque(false);
        barraBusca.add(new JLabel("Filtrar por nome / login:"));

        campoBuscaNome = new JTextField(24);
        campoBuscaNome.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { atualizarTabela(); }
            @Override
            public void removeUpdate(DocumentEvent e) { atualizarTabela(); }
            @Override
            public void changedUpdate(DocumentEvent e) { atualizarTabela(); }
        });
        barraBusca.add(campoBuscaNome);

        btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> campoBuscaNome.setText(""));
        barraBusca.add(btnLimpar);

        String[] colunas = {
            "NOME / LOGIN", "SITUAÇÃO", "POS. SOLO", "PTS SOLO", "POS. COMPETITIVO", "PTS COMPETITIVO"
        };
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaJogadores = new JTable(modeloTabela);
        tabelaJogadores.setRowHeight(26);
        tabelaJogadores.setBackground(new Color(250, 240, 190));

        JPanel bloco = new JPanel(new BorderLayout(8, 8));
        bloco.setOpaque(false);
        bloco.add(barraBusca, BorderLayout.NORTH);
        bloco.add(new JScrollPane(tabelaJogadores), BorderLayout.CENTER);

        centro.add(bloco, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.setPreferredSize(new Dimension(160, 38));
        btnVoltar.addActionListener(e -> {
            dispose();
            MenuInicial.obterInstancia().setVisible(true);
        });
        rodape.add(btnVoltar);

        // Requisito 12: somente o administrador detalha/edita/inativa jogadores.
        if (central.getUsuarioLogado() instanceof Administrador) {
            btnDetalhar = new JButton("Detalhar / Editar Jogador");
            btnDetalhar.setPreferredSize(new Dimension(220, 38));
            btnDetalhar.addActionListener(e -> abrirDetalhes());
            rodape.add(btnDetalhar);

            tabelaJogadores.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        abrirDetalhes();
                    }
                }
            });
        }
        add(rodape, BorderLayout.SOUTH);
    }

    private void abrirDetalhes() {
        int linha = tabelaJogadores.getSelectedRow();
        if (linha < 0 || linha >= jogadoresExibidos.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um jogador na lista.",
                "Detalhar Jogador", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DetalharJogador dialogo = new DetalharJogador(this, jogadoresExibidos.get(linha));
        dialogo.setVisible(true);
        if (dialogo.foiAlterado()) {
            atualizarTabela();
        }
    }

    private void atualizarTabela() {
        rankingSolo = RankingService.calcularRankingSolo(central);
        rankingCompetitivo = RankingService.calcularRankingCompetitivo(central);
        jogadoresExibidos.clear();
        modeloTabela.setRowCount(0);
        String filtro = campoBuscaNome.getText().trim().toLowerCase(Locale.ROOT);

        for (Usuario u : central.copiaListaDeJogadores()) {
            if (!(u instanceof Jogador)) {
                continue;
            }
            String nome = u.getNomeDeUsuario() == null ? "" : u.getNomeDeUsuario();
            if (!filtro.isEmpty() && !nome.toLowerCase(Locale.ROOT).contains(filtro)) {
                continue;
            }

            jogadoresExibidos.add(u);
            LinhaRanking solo = RankingService.localizarJogador(rankingSolo, u);
            LinhaRanking comp = RankingService.localizarJogador(rankingCompetitivo, u);

            modeloTabela.addRow(new Object[]{
                nome,
                u.isAtivo() ? "Ativa" : "Inativa",
                solo != null ? solo.getPosicao() + "º" : "-",
                solo != null ? solo.getPontos() : 0,
                comp != null ? comp.getPosicao() + "º" : "-",
                comp != null ? comp.getPontos() : 0
            });
        }
    }
}
