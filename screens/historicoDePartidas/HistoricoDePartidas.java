package screens.historicoDePartidas;

import config.Central;
import config.Persistencia;
import config.tabelas_base.Jogador;
import config.tabelas_base.Partida;
import config.tabelas_base.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoricoDePartidas extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private JComboBox<String> filtroResultado;
    private JTable tabelaPartidas;
    private DefaultTableModel dadosTabela;
    private JButton botaoLimparFiltro;
    private JButton botaoSimularPartida;
    private JButton botaoVoltar;

    private Persistencia persistencia;
    private Central central;
    private List<Partida> partidas;

    public HistoricoDePartidas() {
        this.persistencia = new Persistencia();
        this.central = persistencia.recuperarCentral();
        this.partidas = (central != null) ? central.copiaListaDePartidas() : new ArrayList<>();

        configurarJanela();
        criarComponentes();
        montarTela();
        configurarAcoes();
        atualizarTabela();
    }

    public void salvarNovaPartida(Partida partida) {
        if (partida == null) {
            return;
        }
        partidas.add(partida);
        if (central != null) {
            central.registrarPartida(partida);
            if (persistencia != null) {
                persistencia.salvarCentral(central);
            }
        }
        atualizarTabela();
    }

    private void configurarJanela() {
        setTitle("Jogo da Forca - Histórico de Partidas");
        setSize(980, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        filtroResultado = new JComboBox<>(new String[]{"Todas", "Vitória", "Derrota", "Em andamento"});

        botaoLimparFiltro = new JButton("Mostrar Todas");
        botaoSimularPartida = new JButton("Registrar Partida Teste");
        botaoVoltar = new JButton("Voltar");

        String[] colunas = {"DATA/HORA", "JOGADOR", "PALAVRA", "MODO", "RESULTADO", "PONTOS", "OBSERVAÇÃO"};
        dadosTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaPartidas = new JTable(dadosTabela);
        tabelaPartidas.setRowHeight(26);
        tabelaPartidas.setBackground(new Color(250, 240, 190));
    }

    private void montarTela() {
        setLayout(new BorderLayout(10, 10));
        add(criarTopo(), BorderLayout.NORTH);
        add(criarCentro(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarTopo() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca"));
        return topo;
    }

    private JPanel criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 5, 25));

        JLabel titulo = new JLabel("Histórico de Partidas", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel barraSuperiorTabela = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraSuperiorTabela.setOpaque(false);
        barraSuperiorTabela.add(new JLabel("Filtrar por resultado:"));
        barraSuperiorTabela.add(filtroResultado);
        barraSuperiorTabela.add(botaoLimparFiltro);
        barraSuperiorTabela.add(botaoSimularPartida);

        JPanel blocoCentral = new JPanel(new BorderLayout(8, 8));
        blocoCentral.setOpaque(false);
        blocoCentral.add(barraSuperiorTabela, BorderLayout.NORTH);
        blocoCentral.add(new JScrollPane(tabelaPartidas), BorderLayout.CENTER);

        centro.add(blocoCentral, BorderLayout.CENTER);
        return centro;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        botaoVoltar.setPreferredSize(new Dimension(150, 38));
        rodape.add(botaoVoltar);
        return rodape;
    }

    private void configurarAcoes() {
        filtroResultado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarTabela();
            }
        });

        botaoLimparFiltro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filtroResultado.setSelectedItem("Todas");
                atualizarTabela();
            }
        });

        botaoSimularPartida.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Usuario jogadorTeste = new Jogador("jogador_teste", "teste@exemplo.com", "1234");
                Partida nova = new Partida(jogadorTeste, "MORANGO");
                nova.setErros(1);
                nova.setPontos(25);
                nova.setVitoria(true);
                nova.setFinalizada(true);
                salvarNovaPartida(nova);
            }
        });

        botaoVoltar.addActionListener(new ObservadorDoBotaoVoltar(this));
    }

    private void atualizarTabela() {
        dadosTabela.setRowCount(0);
        String escolhido = (String) filtroResultado.getSelectedItem();

        for (Partida partida : partidas) {
            String resultado = partida.getResultado();
            if (escolhido != null && !"Todas".equals(escolhido) && !escolhido.equalsIgnoreCase(resultado)) {
                continue;
            }

            String dataFormatada = (partida.getDataHora() != null)
                    ? partida.getDataHora().format(FORMATO_DATA)
                    : "-";

            String nomeJogador = (partida.getJogador() != null)
                    ? partida.getJogador().getNomeDeUsuario()
                    : "-";

            dadosTabela.addRow(new Object[]{
                    dataFormatada,
                    nomeJogador,
                    partida.getPalavra(),
                    partida.getModoDeJogo(),
                    resultado,
                    partida.getPontos(),
                    partida.getObservacao()
            });
        }
    }
}