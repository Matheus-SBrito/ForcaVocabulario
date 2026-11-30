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
import screens.listarJogadores.ListarJogadores;
import screens.enviarAviso.EnviarAviso;
import screens.meusAvisos.MeusAvisos;
import screens.dashboardLetras.DashboardLetras;
import screens.relatorioPalavras.RelatorioPalavras;
import screens.login.Login;

import config.Central;
import config.RankingService;
import config.RankingService.LinhaRanking;
import config.tabelas_base.Administrador;
import config.tabelas_base.Usuario;

public class MenuInicial extends JFrame {

    private static MenuInicial INSTANCIA;

    private JButton btnJogar;
    private JButton btnCadastrarJogador;
    private JButton btnHistoricoPartidas;
    private JButton btnAtualizarVocabulario;
    private JButton btnListarJogadores;
    private JButton btnMinhaConta;
    private JButton btnRankingGlobal;
    private JButton btnEnviarAviso;
    private JButton btnMeusAvisos;
    private JButton btnDashboard;
    private JButton btnRelatorioPalavras;
    private JButton btnExportarPlanilha;
    private JButton btnLogout;

    private JLabel lblPerfilUsuario;
    private JLabel lblSubtituloMenu;
    private JPanel painelBotoes;

    private DefaultTableModel modeloTop6;
    private DefaultTableModel modeloPosicao;

    public MenuInicial() {
        gerarTela();
        gerarComponentes();
        atualizarParaUsuarioLogado();
        setVisible(true);
    }

    public static MenuInicial obterInstancia() {
        if (INSTANCIA == null) {
            INSTANCIA = new MenuInicial();
        } else {
            INSTANCIA.atualizarParaUsuarioLogado();
        }
        return INSTANCIA;
    }

    public void atualizarParaUsuarioLogado() {
        Usuario usuario = Central.obterInstancia().getUsuarioLogado();
        boolean isAdmin = usuario instanceof Administrador;

        if (lblPerfilUsuario != null) {
            if (usuario == null) {
                lblPerfilUsuario.setText("Jogo da Forca - Visitante");
            } else {
                String perfil = isAdmin ? "Administrador" : "Jogador";
                lblPerfilUsuario.setText(
                    "Jogo da Forca  |  Usuário: " + usuario.getNomeDeUsuario() + " (" + perfil + ")"
                );
            }
        }

        if (lblSubtituloMenu != null) {
            lblSubtituloMenu.setText(isAdmin ? "Menu do Administrador" : "Menu do Jogador");
        }

        if (btnCadastrarJogador != null) {
            btnCadastrarJogador.setVisible(isAdmin);
        }
        if (btnAtualizarVocabulario != null) {
            btnAtualizarVocabulario.setVisible(isAdmin);
        }
        if (btnHistoricoPartidas != null) {
            btnHistoricoPartidas.setText(isAdmin ? "Histórico de Partidas" : "Meu Histórico");
        }
        if (btnEnviarAviso != null) {
            btnEnviarAviso.setVisible(isAdmin);
        }
        if (btnRelatorioPalavras != null) {
            btnRelatorioPalavras.setVisible(isAdmin);
        }
        if (btnExportarPlanilha != null) {
            btnExportarPlanilha.setVisible(isAdmin);
        }
        if (btnDashboard != null && painelBotoes != null) {
            // Sem lacunas: o dashboard sobe para logo abaixo do último botão visível da coluna 2.
            GridBagLayout layout = (GridBagLayout) painelBotoes.getLayout();
            GridBagConstraints c = layout.getConstraints(btnDashboard);
            c.gridy = isAdmin ? 3 : 1;
            layout.setConstraints(btnDashboard, c);
        }
        if (btnMeusAvisos != null) {
            boolean jogador = usuario != null && !isAdmin;
            btnMeusAvisos.setVisible(jogador);
            int novos = MeusAvisos.contarNaoLidos(Central.obterInstancia(), usuario);
            btnMeusAvisos.setText(novos > 0 ? "Meus Avisos (" + novos + ")" : "Meus Avisos");
        }

        if (painelBotoes != null) {
            painelBotoes.revalidate();
            painelBotoes.repaint();
        }

        atualizarTabelasRanking();
    }

    private void gerarTela() {
        setTitle("MENU");
        setSize(UtilScreens.LARGURA_PADRAO, UtilScreens.ALTURA_PADRAO);
        UtilScreens.aoFecharEncerrarJanela(this);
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

        btnListarJogadores = new JButton("Listar Jogadores");
        btnListarJogadores.setPreferredSize(tamanhoPadrao);

        btnMinhaConta = new JButton("Minha Conta");
        btnMinhaConta.setPreferredSize(tamanhoPadrao);

        btnRankingGlobal = new JButton("Ranking Global");
        btnRankingGlobal.setPreferredSize(tamanhoPadrao);

        btnEnviarAviso = new JButton("Enviar Avisos");
        btnEnviarAviso.setPreferredSize(tamanhoPadrao);

        btnMeusAvisos = new JButton("Meus Avisos");
        btnMeusAvisos.setPreferredSize(tamanhoPadrao);

        btnDashboard = new JButton("Dashboard de Letras");
        btnDashboard.setPreferredSize(tamanhoPadrao);

        btnRelatorioPalavras = new JButton("Relatório de Palavras");
        btnRelatorioPalavras.setPreferredSize(tamanhoPadrao);

        btnExportarPlanilha = new JButton("Exportar Planilha");
        btnExportarPlanilha.setPreferredSize(tamanhoPadrao);

        btnLogout = new JButton("Sair / Trocar Conta");
        btnLogout.setPreferredSize(tamanhoPadrao);
    }

    private void gerarObservadores() {
        btnJogar.addActionListener(new ObservadorDoBotaoJogar(this));
        btnCadastrarJogador.addActionListener(new ObservadorDoBotaoCadrastarJogador(this));
        btnHistoricoPartidas.addActionListener(new ObservadorDoBotaoHistoricoDePartidas(this));
        btnAtualizarVocabulario.addActionListener(new ObservadorDoBotaoAtualizarVocabulario(this));
        btnListarJogadores.addActionListener(e -> {
            new ListarJogadores().setVisible(true);
            dispose();
        });
        btnMinhaConta.addActionListener(new ObservadorDoBotaoMinhaConta(this));
        btnRankingGlobal.addActionListener(new ObservadorDoBotaoRankingGlobal(this));
        btnEnviarAviso.addActionListener(e -> {
            new EnviarAviso().setVisible(true);
            dispose();
        });
        btnMeusAvisos.addActionListener(e -> {
            new MeusAvisos().setVisible(true);
            dispose();
        });
        btnDashboard.addActionListener(e -> {
            new DashboardLetras().setVisible(true);
            dispose();
        });
        btnRelatorioPalavras.addActionListener(e -> {
            new RelatorioPalavras().setVisible(true);
            dispose();
        });
        btnExportarPlanilha.addActionListener(e -> exportarPlanilha());
        btnLogout.addActionListener(e -> {
            Central.obterInstancia().setUsuarioLogado(null);
            dispose();
            Login.obterInstancia();
        });
    }

    // Requisito 17: planilha .xls com login, e-mail e total de pontos (somente administrador).
    private void exportarPlanilha() {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Salvar planilha de jogadores");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Planilha Excel (*.xls)", "xls"));
        chooser.setSelectedFile(new java.io.File("jogadores.xls"));
        if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File arquivo = chooser.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".xls")) {
            arquivo = new java.io.File(arquivo.getParentFile(), arquivo.getName() + ".xls");
        }

        try {
            int total = config.PlanilhaXlsService.exportarJogadores(Central.obterInstancia(), arquivo);
            javax.swing.JOptionPane.showMessageDialog(this,
                "Planilha exportada com " + total + " jogador(es):\n" + arquivo.getAbsolutePath());
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Não foi possível gerar a planilha: " + ex.getMessage(),
                "Exportar Planilha", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void montarTela() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        lblPerfilUsuario = new JLabel("Jogo da Forca");
        lblPerfilUsuario.setFont(new Font("Arial", Font.BOLD, 13));
        painelTopo.add(lblPerfilUsuario);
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
        JPanel painelEsquerdo = new JPanel(new BorderLayout(10, 10));
        painelEsquerdo.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelEsquerdo.setBackground(UtilScreens.AMARELO_CLARO);

        lblSubtituloMenu = new JLabel("Jogo da forca !!", SwingConstants.CENTER);
        lblSubtituloMenu.setFont(new Font("Arial", Font.BOLD, 24));
        painelEsquerdo.add(lblSubtituloMenu, BorderLayout.NORTH);

        painelBotoes = new JPanel(new GridBagLayout());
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
        painelBotoes.add(btnRankingGlobal, gbc);

        gbc.gridy = 3;
        painelBotoes.add(btnListarJogadores, gbc);

        gbc.gridy = 4;
        painelBotoes.add(btnMinhaConta, gbc);

        gbc.gridy = 5;
        painelBotoes.add(btnLogout, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        painelBotoes.add(btnCadastrarJogador, gbc);

        gbc.gridy = 1;
        painelBotoes.add(btnAtualizarVocabulario, gbc);

        gbc.gridy = 2;
        painelBotoes.add(btnEnviarAviso, gbc);

        gbc.gridy = 0;
        painelBotoes.add(btnMeusAvisos, gbc);

        gbc.gridy = 3;
        painelBotoes.add(btnDashboard, gbc);

        gbc.gridy = 4;
        painelBotoes.add(btnRelatorioPalavras, gbc);

        gbc.gridy = 5;
        painelBotoes.add(btnExportarPlanilha, gbc);

        painelEsquerdo.add(painelBotoes, BorderLayout.CENTER);
        return painelEsquerdo;
    }

    private JPanel criarPainelDireito() {
        JPanel painelDireito = new JPanel();
        painelDireito.setLayout(new BoxLayout(painelDireito, BoxLayout.Y_AXIS));
        painelDireito.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelDireito.setBackground(UtilScreens.AMARELO_CLARO);

        JLabel lblTop6 = new JLabel("Ranking Solo - Top 6");
        lblTop6.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelDireito.add(lblTop6);
        painelDireito.add(Box.createVerticalStrut(5));

        String[] colunasTop = {"Jogador", "Pontos", "Posição"};

        modeloTop6 = new DefaultTableModel(colunasTop, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelaTop6 = new JTable(modeloTop6);
        tabelaTop6.setRowHeight(24);
        tabelaTop6.setBackground(UtilScreens.AREIA);

        JScrollPane scrollTop6 = new JScrollPane(tabelaTop6);
        scrollTop6.setPreferredSize(new Dimension(350, 165));
        painelDireito.add(scrollTop6);

        painelDireito.add(Box.createVerticalStrut(20));

        JLabel lblPosicaoAtual = new JLabel("Sua posição atual (Solo e Competitivo)");
        lblPosicaoAtual.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelDireito.add(lblPosicaoAtual);
        painelDireito.add(Box.createVerticalStrut(5));

        String[] colunasPos = {"Ranking", "Pontos", "Posição"};
        modeloPosicao = new DefaultTableModel(colunasPos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelaPosicao = new JTable(modeloPosicao);
        tabelaPosicao.setRowHeight(24);
        tabelaPosicao.setBackground(UtilScreens.AREIA);

        JScrollPane scrollPosicao = new JScrollPane(tabelaPosicao);
        scrollPosicao.setPreferredSize(new Dimension(350, 80));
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

        Central central = Central.obterInstancia();
        List<LinhaRanking> rankingSolo = RankingService.calcularRankingSolo(central);
        List<LinhaRanking> rankingComp = RankingService.calcularRankingCompetitivo(central);

        for (int i = 0; i < rankingSolo.size() && i < 6; i++) {
            LinhaRanking linha = rankingSolo.get(i);
            modeloTop6.addRow(new Object[]{
                linha.getNome(),
                linha.getPontos(),
                linha.getPosicao() + "º"
            });
        }

        Usuario conectado = central.getUsuarioLogado();
        LinhaRanking minhaSolo = RankingService.localizarJogador(rankingSolo, conectado);
        LinhaRanking minhaComp = RankingService.localizarJogador(rankingComp, conectado);

        modeloPosicao.addRow(new Object[]{
            "Solo",
            minhaSolo == null ? 0 : minhaSolo.getPontos(),
            minhaSolo == null ? "-" : minhaSolo.getPosicao() + "º"
        });
        modeloPosicao.addRow(new Object[]{
            "Competitivo",
            minhaComp == null ? 0 : minhaComp.getPontos(),
            minhaComp == null ? "-" : minhaComp.getPosicao() + "º"
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuInicial.obterInstancia();
        });
    }
}
