package screens.menuInicial;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;

import screens.UtilScreens;

import config.Central;
import config.RankingService;
import config.RankingService.LinhaRanking;
import config.tabelas_base.Usuario;

public class MenuInicial extends JFrame {

    private static MenuInicial INSTANCIA;

    private JButton btnJogar;
    private JButton btnCadastrarJogador;
    private JButton btnHistoricoPartidas;
    private JButton btnAtualizarVocabulario;
    private JButton btnMinhaConta;
    private JButton btnRankingGlobal;
    private JButton btnConfiguracoes;

    private DefaultTableModel modeloTop6;
    private DefaultTableModel modeloPosicao;

    public MenuInicial() {

        gerarTela();
        gerarComponentes();

        setVisible(true);
    }

    public static MenuInicial obterInstancia() {

        if (INSTANCIA == null) {
            INSTANCIA = new MenuInicial();
        }

        return INSTANCIA;
    }

    private void gerarTela() {

        setTitle("MENU");

        setSize(
            UtilScreens.LARGURA_PADRAO,
            UtilScreens.ALTURA_PADRAO
        );

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void gerarComponentes() {

        gerarBotoes();
        gerarObservadores();
        montarTela();
    }

    private void gerarBotoes() {

        Dimension tamanhoPadrao = new Dimension(170, 35);

        btnJogar = new JButton("Jogar");
        btnJogar.setPreferredSize(tamanhoPadrao);

        btnCadastrarJogador = new JButton("Cadastrar Jogador");
        btnCadastrarJogador.setPreferredSize(tamanhoPadrao);

        btnHistoricoPartidas = new JButton("Histórico de Partidas");
        btnHistoricoPartidas.setPreferredSize(tamanhoPadrao);

        btnAtualizarVocabulario = new JButton("Atualizar Vocabulário");
        btnAtualizarVocabulario.setPreferredSize(tamanhoPadrao);

        btnMinhaConta = new JButton("Minha Conta");
        btnMinhaConta.setPreferredSize(tamanhoPadrao);

        btnRankingGlobal = new JButton("Ranking Global");
        btnRankingGlobal.setPreferredSize(tamanhoPadrao);

        btnConfiguracoes = new JButton("Configurações");
        btnConfiguracoes.setPreferredSize(tamanhoPadrao);
    }

    private void gerarObservadores() {

        btnJogar.addActionListener(
            new ObservadorDoBotaoJogar(this)
        );

        btnCadastrarJogador.addActionListener(
            new ObservadorDoBotaoCadrastarJogador(this)
        );

        btnHistoricoPartidas.addActionListener(
            new ObservadorDoBotaoHistoricoDePartidas(this)
        );

        btnAtualizarVocabulario.addActionListener(
            new ObservadorDoBotaoAtualizarVocabulario(this)
        );

        btnMinhaConta.addActionListener(
            new ObservadorDoBotaoMinhaConta(this)
        );

        btnRankingGlobal.addActionListener(
            new ObservadorDoBotaoRankingGlobal(this)
        );

        btnConfiguracoes.addActionListener(
            new ObservadorDoBotaoConfiguracoes(this)
        );
    }

    private void montarTela() {

        JPanel painelTopo = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        painelTopo.add(new JLabel("Jogo da Forca"));
        painelTopo.setBackground(UtilScreens.AMARELO_CLARO);

        add(painelTopo, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            criarPainelEsquerdo(),
            criarPainelDireito()
        );

        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(5);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel criarPainelEsquerdo() {

        JPanel painelEsquerdo = new JPanel(
            new BorderLayout(10, 10)
        );

        painelEsquerdo.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        painelEsquerdo.setBackground(UtilScreens.AMARELO_CLARO);

        JLabel lblTitulo = new JLabel(
            "Jogo da forca !!",
            SwingConstants.CENTER
        );

        lblTitulo.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        painelEsquerdo.add(lblTitulo, BorderLayout.NORTH);

        JPanel painelBotoes = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        painelBotoes.setBackground(UtilScreens.AMARELO_CLARO);

        gbc.gridx = 0;
        gbc.gridy = 0;
        painelBotoes.add(btnJogar, gbc);

        gbc.gridy = 1;
        painelBotoes.add(btnHistoricoPartidas, gbc);

        gbc.gridy = 2;
        painelBotoes.add(btnMinhaConta, gbc);

        gbc.gridy = 3;
        painelBotoes.add(btnRankingGlobal, gbc);

        gbc.gridy = 4;
        painelBotoes.add(btnConfiguracoes, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        painelBotoes.add(btnCadastrarJogador, gbc);

        gbc.gridy = 1;
        painelBotoes.add(btnAtualizarVocabulario, gbc);

        painelEsquerdo.add(
            painelBotoes,
            BorderLayout.CENTER
        );

        return painelEsquerdo;
    }

    private JPanel criarPainelDireito() {

        JPanel painelDireito = new JPanel();

        painelDireito.setLayout(
            new BoxLayout(painelDireito, BoxLayout.Y_AXIS)
        );

        painelDireito.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        painelDireito.setBackground(UtilScreens.AMARELO_CLARO);

        JLabel lblTop6 = new JLabel("Ranking - 6 melhores");

        lblTop6.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelDireito.add(lblTop6);
        painelDireito.add(Box.createVerticalStrut(5));

        String[] colunas = {
            "Nome do jogador",
            "Pontos",
            "Posição"
        };

        modeloTop6 = new DefaultTableModel(colunas, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelaTop6 = new JTable(modeloTop6);

        tabelaTop6.setRowHeight(24);
        tabelaTop6.setBackground(UtilScreens.AREIA);

        JScrollPane scrollTop6 = new JScrollPane(tabelaTop6);

        scrollTop6.setPreferredSize(
            new Dimension(350, 150)
        );

        painelDireito.add(scrollTop6);

        painelDireito.add(Box.createVerticalStrut(25));

        JLabel lblPosicaoAtual = new JLabel("Sua posição atual");

        lblPosicaoAtual.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelDireito.add(lblPosicaoAtual);
        painelDireito.add(Box.createVerticalStrut(5));

        modeloPosicao = new DefaultTableModel(colunas, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelaPosicao = new JTable(modeloPosicao);

        tabelaPosicao.setRowHeight(24);
        tabelaPosicao.setBackground(UtilScreens.AREIA);

        JScrollPane scrollPosicao = new JScrollPane(tabelaPosicao);

        scrollPosicao.setPreferredSize(
            new Dimension(350, 60)
        );

        painelDireito.add(scrollPosicao);

        atualizarTabelasRanking();

        return painelDireito;
    }

    private void atualizarTabelasRanking() {

        if (modeloTop6 == null || modeloPosicao == null) {
            return;
        }

        modeloTop6.setRowCount(0);
        modeloPosicao.setRowCount(0);

        List<LinhaRanking> ranking =
            RankingService.calcular(Central.obterInstancia());

        for (int i = 0; i < ranking.size() && i < 6; i++) {

            LinhaRanking linha = ranking.get(i);

            modeloTop6.addRow(
                new Object[] {
                    linha.getNome(),
                    linha.getPontos(),
                    linha.getPosicao()
                }
            );
        }

        Usuario conectado =
            Central.obterInstancia().getUsuarioLogado();

        LinhaRanking minhaLinha =
            RankingService.localizarJogador(ranking, conectado);

        if (minhaLinha == null) {

            modeloPosicao.addRow(
                new Object[] {
                    conectado == null
                        ? "Não conectado"
                        : conectado.getNomeDeUsuario(),
                    0,
                    "Sem pontuação"
                }
            );

        } else {

            modeloPosicao.addRow(
                new Object[] {
                    minhaLinha.getNome(),
                    minhaLinha.getPontos(),
                    minhaLinha.getPosicao()
                }
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MenuInicial.obterInstancia();
        });
    }
}