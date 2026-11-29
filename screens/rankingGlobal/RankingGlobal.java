package screens.rankingGlobal;
import config.Central;
import config.Persistencia;
import config.tabelas_base.Partida;
import config.tabelas_base.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        setTitle("Jogo da Forca - Ranking");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private List<Partida> carregarPartidas() {
        Persistencia persistencia = new Persistencia();
        Central central = persistencia.recuperarCentral();
        if (central != null) {
            return central.copiaListaDePartidas();
        }
        return new ArrayList<>();
    }

    private Object[][] calcularDadosRanking(List<Partida> partidas, LocalDateTime limiteInicial) {
        Map<String, Integer> pontuacaoPorJogador = new LinkedHashMap<>();

        if (partidas != null) {
            for (Partida partida : partidas) {
                if (partida == null) {
                    continue;
                }

                LocalDateTime dataHora = partida.getDataHora();
                if (limiteInicial != null && (dataHora == null || dataHora.isBefore(limiteInicial))) {
                    continue;
                }

                Usuario jogador = partida.getJogador();
                if (jogador == null || jogador.getNomeDeUsuario() == null || jogador.getNomeDeUsuario().isBlank()) {
                    continue;
                }

                String nome = jogador.getNomeDeUsuario();
                int pontosAtuais = pontuacaoPorJogador.getOrDefault(nome, 0);
                pontuacaoPorJogador.put(nome, pontosAtuais + partida.getPontos());
            }
        }

        List<Map.Entry<String, Integer>> ordenado =
                new ArrayList<>(pontuacaoPorJogador.entrySet());

        ordenado.sort(
            Map.Entry.<String, Integer>comparingByValue(
                Comparator.reverseOrder())
                    .thenComparing(Map.Entry::getKey)
        );

        Object[][] dados = new Object[ordenado.size()][2];

        for (int i = 0; i < ordenado.size(); i++) {
            dados[i][0] = ordenado.get(i).getKey();
            dados[i][1] = ordenado.get(i).getValue();
        }

        return dados;
    }
    private void criarComponentes() {
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelTopo.setBackground(new Color(245, 240, 210));
        painelTopo.add(new JLabel("Jogo da Forca"));
        add(painelTopo, BorderLayout.NORTH);

        JPanel painelCentro = new JPanel(new BorderLayout(10, 15));
        painelCentro.setOpaque(false);
        painelCentro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JLabel lblTitulo = new JLabel("Ranking", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 28));
        painelCentro.add(lblTitulo, BorderLayout.NORTH);

        List<Partida> partidas = carregarPartidas();
        LocalDateTime agora = LocalDateTime.now();

        JPanel painelTabelas = new JPanel(new GridLayout(1, 2, 25, 0));
        painelTabelas.setOpaque(false);

        String[] colunas = {"JOGADOR", "PONTOS"};
        Object[][] dadosSemanal = calcularDadosRanking(partidas, agora.minusDays(7));
        Object[][] dadosMensal = calcularDadosRanking(partidas, agora.minusDays(30));

        painelTabelas.add(criarBlocoTabela("Semanal", colunas, dadosSemanal));
        painelTabelas.add(criarBlocoTabela("Mensal", colunas, dadosMensal));

        painelCentro.add(painelTabelas, BorderLayout.CENTER);
        add(painelCentro, BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        painelInferior.setOpaque(false);

        btnSair = new JButton("Sair");
        btnSair.setPreferredSize(new Dimension(150, 38));
        painelInferior.add(btnSair);

        add(painelInferior, BorderLayout.SOUTH);
    }

    private JPanel criarBlocoTabela(String titulo, String[] colunas, Object[][] dados) {
        JPanel bloco = new JPanel(new BorderLayout(5, 8));
        bloco.setOpaque(false);

        JLabel lblSubtitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        bloco.add(lblSubtitulo, BorderLayout.NORTH);

        DefaultTableModel modelo = new DefaultTableModel(dados, colunas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(28);
        tabela.setBackground(new Color(250, 240, 190));

        JScrollPane scrollPane = new JScrollPane(tabela);
        bloco.add(scrollPane, BorderLayout.CENTER);

        return bloco;
    }
}