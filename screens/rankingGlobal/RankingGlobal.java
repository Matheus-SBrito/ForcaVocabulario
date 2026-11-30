package screens.rankingGlobal;

import screens.UtilScreens;
import config.Central;
import config.RankingService;
import config.RankingService.LinhaRanking;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RankingGlobal extends JFrame {
    private JButton btnSair;

    public RankingGlobal() {
        inicializarJanela();
        criarComponentes();
        gerarObservadores();
    }

    private void gerarObservadores() {
        btnSair.addActionListener(new ObservadorDoBotaoSair(this));
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Rankings (Solo e Competitivo)");
        setSize(980, 620);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private Object[][] converterLinhas(List<LinhaRanking> linhas) {
        Object[][] dados = new Object[linhas.size()][4];
        for (int i = 0; i < linhas.size(); i++) {
            LinhaRanking l = linhas.get(i);
            dados[i][0] = l.getPosicao() + "º";
            dados[i][1] = l.getNome();
            dados[i][2] = l.isAtivo() ? "Ativa" : "Inativa";
            dados[i][3] = l.getPontos();
        }
        return dados;
    }

    private void criarComponentes() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelTopo.setBackground(new Color(245, 240, 210));
        painelTopo.add(new JLabel("Jogo da Forca - Rankings Oficiais"));
        add(painelTopo, BorderLayout.NORTH);

        JPanel painelCentro = new JPanel(new BorderLayout(10, 15));
        painelCentro.setOpaque(false);
        painelCentro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JLabel lblTitulo = new JLabel("Rankings: Solo e Competitivo", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        painelCentro.add(lblTitulo, BorderLayout.NORTH);

        Central central = Central.obterInstancia();
        List<LinhaRanking> solo = RankingService.calcularRankingSolo(central);
        List<LinhaRanking> competitivo = RankingService.calcularRankingCompetitivo(central);

        JPanel painelTabelas = new JPanel(new GridLayout(1, 2, 25, 0));
        painelTabelas.setOpaque(false);

        String[] colunas = {"POSIÇÃO", "JOGADOR", "CONTA", "PONTOS"};
        painelTabelas.add(criarBlocoTabela("Ranking Solo (Soma das Partidas)", colunas, converterLinhas(solo)));
        painelTabelas.add(criarBlocoTabela("Ranking Competitivo (3 vitória / 1 empate)", colunas, converterLinhas(competitivo)));

        painelCentro.add(painelTabelas, BorderLayout.CENTER);
        add(painelCentro, BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        painelInferior.setOpaque(false);

        btnSair = new JButton("Voltar ao Menu");
        btnSair.setPreferredSize(new Dimension(160, 38));
        painelInferior.add(btnSair);

        add(painelInferior, BorderLayout.SOUTH);
    }

    private JPanel criarBlocoTabela(String titulo, String[] colunas, Object[][] dados) {
        JPanel bloco = new JPanel(new BorderLayout(5, 8));
        bloco.setOpaque(false);

        JLabel lblSubtitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        bloco.add(lblSubtitulo, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(dados, colunas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(26);
        tabela.setBackground(new Color(250, 240, 190));

        JScrollPane scrollPane = new JScrollPane(tabela);
        bloco.add(scrollPane, BorderLayout.CENTER);

        return bloco;
    }
}
