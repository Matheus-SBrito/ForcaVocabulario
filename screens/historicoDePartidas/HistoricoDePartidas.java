package screens.historicoDePartidas;

import screens.UtilScreens;
import config.Central;
import config.RankingService;
import config.tabelas_base.Administrador;
import config.tabelas_base.Partida;
import config.tabelas_base.Partida.Palpite;
import config.tabelas_base.Partida.SubPartida;
import config.tabelas_base.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoricoDePartidas extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JComboBox<String> filtroTipo;
    private JComboBox<String> filtroResultado;
    private JTextField campoFiltroJogador;
    private JTextField campoDataInicio;
    private JTextField campoDataFim;
    private JButton botaoFiltrar;
    private JButton botaoLimparFiltro;
    private JButton botaoDetalhes;
    private JButton botaoVoltar;

    private JTable tabelaPartidas;
    private DefaultTableModel dadosTabela;

    private final Central central;
    private final List<Partida> todasPartidas;
    private final List<Partida> partidasFiltradas = new ArrayList<>();
    // Requisito 11: a listagem completa (todos os jogadores) é exclusiva do administrador.
    // Jogadores comuns veem apenas as próprias partidas.
    private final boolean administrador;

    public HistoricoDePartidas() {
        this.central = Central.obterInstancia();
        Usuario logado = (central != null) ? central.getUsuarioLogado() : null;
        this.administrador = logado instanceof Administrador;

        List<Partida> partidas = (central != null) ? central.copiaListaDePartidas() : new ArrayList<>();
        if (!administrador) {
            partidas = somenteDoJogador(partidas, logado);
        }
        this.todasPartidas = partidas;

        configurarJanela();
        criarComponentes();
        montarTela();
        configurarAcoes();
        atualizarTabela();
    }

    private static List<Partida> somenteDoJogador(List<Partida> partidas, Usuario jogador) {
        List<Partida> minhas = new ArrayList<>();
        String chave = RankingService.chave(jogador);
        if (chave == null) {
            return minhas;
        }
        for (Partida p : partidas) {
            if (p == null) {
                continue;
            }
            for (Usuario u : p.getJogadores()) {
                if (chave.equals(RankingService.chave(u))) {
                    minhas.add(p);
                    break;
                }
            }
        }
        return minhas;
    }

    private void configurarJanela() {
        setTitle("Jogo da Forca - " + (administrador ? "Histórico de Partidas" : "Meu Histórico de Partidas"));
        setSize(1040, 620);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        filtroTipo = new JComboBox<>(new String[]{"Todos", "Solo", "Competitiva"});
        filtroResultado = new JComboBox<>(new String[]{"Todas", "Vitória", "Empate", "Derrota", "Em andamento"});
        campoFiltroJogador = new JTextField(12);
        campoDataInicio = new JTextField(8);
        campoDataFim = new JTextField(8);

        botaoFiltrar = new JButton("Filtrar");
        botaoLimparFiltro = new JButton("Limpar Filtros");
        botaoDetalhes = new JButton("Ver Detalhes da Partida");
        botaoVoltar = new JButton("Voltar");

        String[] colunas = {
            "DATA/HORA", "TIPO", "JOGADORES", "PALAVRA(S)", "DIFICULDADE", "RESULTADO", "PONTUAÇÃO"
        };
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
        topo.add(new JLabel("Jogo da Forca - Histórico de Partidas"));
        return topo;
    }

    private JPanel criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 5, 25));

        JLabel titulo = new JLabel(administrador ? "Histórico de Partidas" : "Meu Histórico de Partidas",
            SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barraFiltros.setOpaque(false);
        barraFiltros.add(new JLabel("Tipo:"));
        barraFiltros.add(filtroTipo);
        barraFiltros.add(new JLabel("Resultado:"));
        barraFiltros.add(filtroResultado);
        if (administrador) {
            barraFiltros.add(new JLabel("Jogador:"));
            barraFiltros.add(campoFiltroJogador);
        }
        barraFiltros.add(new JLabel("De (dd/MM/yyyy):"));
        barraFiltros.add(campoDataInicio);
        barraFiltros.add(new JLabel("Até:"));
        barraFiltros.add(campoDataFim);
        barraFiltros.add(botaoFiltrar);
        barraFiltros.add(botaoLimparFiltro);

        JPanel blocoCentral = new JPanel(new BorderLayout(8, 8));
        blocoCentral.setOpaque(false);
        blocoCentral.add(barraFiltros, BorderLayout.NORTH);
        blocoCentral.add(new JScrollPane(tabelaPartidas), BorderLayout.CENTER);

        centro.add(blocoCentral, BorderLayout.CENTER);
        return centro;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        rodape.setOpaque(false);
        botaoDetalhes.setPreferredSize(new Dimension(200, 38));
        botaoVoltar.setPreferredSize(new Dimension(150, 38));
        rodape.add(botaoDetalhes);
        rodape.add(botaoVoltar);
        return rodape;
    }

    private void configurarAcoes() {
        filtroTipo.addActionListener(e -> atualizarTabela());
        filtroResultado.addActionListener(e -> atualizarTabela());
        botaoFiltrar.addActionListener(e -> atualizarTabela());

        botaoLimparFiltro.addActionListener(e -> {
            filtroTipo.setSelectedItem("Todos");
            filtroResultado.setSelectedItem("Todas");
            campoFiltroJogador.setText("");
            campoDataInicio.setText("");
            campoDataFim.setText("");
            atualizarTabela();
        });

        botaoDetalhes.addActionListener(e -> abrirDetalhesSelecionada());

        tabelaPartidas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalhesSelecionada();
                }
            }
        });

        botaoVoltar.addActionListener(new ObservadorDoBotaoVoltar(this));
    }

    private LocalDate parseData(String texto, String nomeCampo) {
        String s = texto == null ? "" : texto.trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(s, FORMATO_DATA);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Data inválida em '" + nomeCampo + "'. Use o formato dd/MM/yyyy.",
                "Filtro de Data",
                JOptionPane.WARNING_MESSAGE
            );
            return LocalDate.MIN;
        }
    }

    private void atualizarTabela() {
        LocalDate inicio = parseData(campoDataInicio.getText(), "De");
        if (inicio == LocalDate.MIN) {
            return;
        }
        LocalDate fim = parseData(campoDataFim.getText(), "Até");
        if (fim == LocalDate.MIN) {
            return;
        }

        dadosTabela.setRowCount(0);
        partidasFiltradas.clear();

        String tipoEscolhido = (String) filtroTipo.getSelectedItem();
        String resultadoEscolhido = (String) filtroResultado.getSelectedItem();
        String filtroNome = campoFiltroJogador.getText().trim().toLowerCase(Locale.ROOT);

        for (Partida partida : todasPartidas) {
            if (partida == null) {
                continue;
            }

            if (tipoEscolhido != null && !"Todos".equals(tipoEscolhido)
                    && !tipoEscolhido.equalsIgnoreCase(partida.getModoDeJogo())) {
                continue;
            }

            String resultado = partida.getResultado();
            if (resultadoEscolhido != null && !"Todas".equals(resultadoEscolhido)) {
                if ("Vitória".equals(resultadoEscolhido)) {
                    if (!resultado.toLowerCase(Locale.ROOT).startsWith("vitória")) {
                        continue;
                    }
                } else if (!resultadoEscolhido.equalsIgnoreCase(resultado)) {
                    continue;
                }
            }

            if (!filtroNome.isEmpty()) {
                boolean encontrou = false;
                for (Usuario u : partida.getJogadores()) {
                    if (u != null && u.getNomeDeUsuario() != null
                            && u.getNomeDeUsuario().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                        encontrou = true;
                        break;
                    }
                }
                if (!encontrou) {
                    continue;
                }
            }

            if (inicio != null && (partida.getDataHora() == null
                    || partida.getDataHora().toLocalDate().isBefore(inicio))) {
                continue;
            }

            if (fim != null && (partida.getDataHora() == null
                    || partida.getDataHora().toLocalDate().isAfter(fim))) {
                continue;
            }

            partidasFiltradas.add(partida);

            String dataFormatada = (partida.getDataHora() != null)
                ? partida.getDataHora().format(FORMATO_DATA_HORA)
                : "-";

            dadosTabela.addRow(new Object[]{
                dataFormatada,
                partida.getModoDeJogo(),
                partida.getJogadoresFormatado(),
                partida.getPalavrasFormatadas(),
                partida.getDescricaoDificuldade(),
                resultado,
                partida.getPontuacaoFormatada()
            });
        }
    }

    private void abrirDetalhesSelecionada() {
        int row = tabelaPartidas.getSelectedRow();
        if (row < 0 || row >= partidasFiltradas.size()) {
            JOptionPane.showMessageDialog(this, "Selecione uma partida na tabela para ver os detalhes.");
            return;
        }

        Partida partida = partidasFiltradas.get(row);
        StringBuilder sb = new StringBuilder();
        sb.append("Data/Hora: ").append(partida.getDataHora() != null ? partida.getDataHora().format(FORMATO_DATA_HORA) : "-").append("\n");
        sb.append("Tipo: ").append(partida.getModoDeJogo()).append("\n");
        sb.append("Jogadores: ").append(partida.getJogadoresFormatado()).append("\n");
        sb.append("Dificuldade: ").append(partida.getDescricaoDificuldade()).append("\n");
        sb.append("Palavras utilizadas: ").append(partida.getPalavrasFormatadas()).append("\n");
        sb.append("Resultado final: ").append(partida.getResultado()).append("\n");
        sb.append("Pontuação: ").append(partida.getPontuacaoFormatada()).append("\n\n");

        if (partida.isCompetitiva() && !partida.getSubPartidas().isEmpty()) {
            sb.append("=== Sub-partidas do Confronto ===\n");
            for (SubPartida sub : partida.getSubPartidas()) {
                sb.append("Sub-partida ").append(sub.getNumeroSubPartida())
                  .append(" | Palavra: ").append(sub.getPalavra())
                  .append(" | Iniciador: ").append(sub.getJogadorIniciadorNome())
                  .append(" | Vencedor: ").append(sub.getJogadorVencedorNome() == null ? "Sem vencedor" : sub.getJogadorVencedorNome())
                  .append(" | Erros totais: ").append(sub.getErrosTotais())
                  .append("\n");
                sb.append("  Pontuações: ").append(sub.getPontosPorJogador()).append("\n");
                for (String log : sub.getLogs()) {
                    sb.append("  - ").append(log).append("\n");
                }
                sb.append("\n");
            }
        }

        if (!partida.getPalpites().isEmpty()) {
            sb.append("=== Palpites Registrados ===\n");
            for (Palpite p : partida.getPalpites()) {
                sb.append("- ").append(p.getJogadorNome())
                  .append(": '").append(p.getLetra()).append("' -> ")
                  .append(p.isPresenteNaPalavra() ? "Presente" : "Ausente")
                  .append("\n");
            }
            sb.append("\n");
        }

        if (!partida.getLogs().isEmpty()) {
            sb.append("=== Logs da Partida ===\n");
            for (String log : partida.getLogs()) {
                sb.append("- ").append(log).append("\n");
            }
        }

        JTextArea area = new JTextArea(sb.toString(), 22, 65);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "Detalhes da Partida",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}
