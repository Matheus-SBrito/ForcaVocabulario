package screens.dashboardLetras;

import config.Central;
import config.JogoForcaService;
import config.tabelas_base.Partida;
import config.tabelas_base.Partida.Palpite;
import screens.UtilScreens;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

/**
 * Dashboard estatístico dos palpites por letra (requisito 15): quantas vezes cada
 * letra foi escolhida e quantas vezes estava presente ou ausente da palavra.
 */
public class DashboardLetras extends JFrame {

    private static final Color COR_PRESENTE = new Color(0x84A59D);
    private static final Color COR_AUSENTE = new Color(255, 145, 77);

    private final int[] presentes = new int[26];
    private final int[] ausentes = new int[26];
    private int totalPalpites;

    public DashboardLetras() {
        calcularEstatisticas();
        inicializarJanela();
        criarComponentes();
    }

    private void calcularEstatisticas() {
        for (Partida partida : Central.obterInstancia().copiaListaDePartidas()) {
            if (partida == null) {
                continue;
            }
            for (Palpite p : partida.getPalpites()) {
                int indice = JogoForcaService.normalizarLetra(p.getLetra()) - 'A';
                if (indice < 0 || indice >= 26) {
                    continue;
                }
                if (p.isPresenteNaPalavra()) {
                    presentes[indice]++;
                } else {
                    ausentes[indice]++;
                }
                totalPalpites++;
            }
        }
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Dashboard de Letras");
        setSize(1040, 680);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Estatísticas de Palpites"));
        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 25, 5, 25));

        JLabel titulo = new JLabel("Dashboard: Palpites por Letra", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel corpo = new JPanel(new GridLayout(1, 2, 20, 0));
        corpo.setOpaque(false);
        corpo.add(criarBlocoTabela());
        corpo.add(criarBlocoGrafico());
        centro.add(corpo, BorderLayout.CENTER);

        JLabel resumo = new JLabel(
            "Total de palpites registrados: " + totalPalpites, SwingConstants.CENTER);
        resumo.setFont(new Font("Arial", Font.BOLD, 13));
        centro.add(resumo, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.setPreferredSize(new Dimension(160, 38));
        btnVoltar.addActionListener(e -> UtilScreens.voltarAoMenu(this));
        rodape.add(btnVoltar);
        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel criarBlocoTabela() {
        JPanel bloco = new JPanel(new BorderLayout(5, 8));
        bloco.setOpaque(false);

        JLabel sub = new JLabel("Taxa por letra", SwingConstants.CENTER);
        sub.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        bloco.add(sub, BorderLayout.NORTH);

        String[] colunas = {"LETRA", "VEZES", "% PALPITES", "PRESENTE", "AUSENTE", "% PRESENTE"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < 26; i++) {
            int escolhida = presentes[i] + ausentes[i];
            modelo.addRow(new Object[]{
                String.valueOf((char) ('A' + i)),
                escolhida,
                percentual(escolhida, totalPalpites),
                presentes[i],
                ausentes[i],
                percentual(presentes[i], escolhida)
            });
        }

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(22);
        tabela.setBackground(new Color(250, 240, 190));
        bloco.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return bloco;
    }

    private JPanel criarBlocoGrafico() {
        JPanel bloco = new JPanel(new BorderLayout(5, 8));
        bloco.setOpaque(false);

        JLabel sub = new JLabel("Palpites por letra (na palavra x fora)", SwingConstants.CENTER);
        sub.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        bloco.add(sub, BorderLayout.NORTH);

        bloco.add(new PainelGrafico(), BorderLayout.CENTER);

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 2));
        legenda.setOpaque(false);
        legenda.add(itemLegenda(COR_PRESENTE, "Letra presente na palavra"));
        legenda.add(itemLegenda(COR_AUSENTE, "Letra ausente"));
        bloco.add(legenda, BorderLayout.SOUTH);
        return bloco;
    }

    private JLabel itemLegenda(Color cor, String texto) {
        JLabel l = new JLabel(texto);
        l.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(cor);
                g.fillRect(x, y, 12, 12);
                g.setColor(Color.BLACK);
                g.drawRect(x, y, 12, 12);
            }
            @Override
            public int getIconWidth() { return 13; }
            @Override
            public int getIconHeight() { return 13; }
        });
        return l;
    }

    private static String percentual(int parte, int total) {
        if (total == 0) {
            return "0,0%";
        }
        return String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", parte * 100.0 / total);
    }

    /** Gráfico de barras empilhadas, uma barra por letra. */
    private class PainelGrafico extends JPanel {

        PainelGrafico() {
            setBackground(UtilScreens.AREIA);
            setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int maximo = 1;
            for (int i = 0; i < 26; i++) {
                maximo = Math.max(maximo, presentes[i] + ausentes[i]);
            }

            int margem = 28;
            int largura = getWidth() - 2 * margem;
            int alturaUtil = getHeight() - 2 * margem;
            int base = getHeight() - margem;
            double larguraBarra = largura / 26.0;

            g2.setFont(new Font("Arial", Font.PLAIN, 11));
            g2.setColor(Color.BLACK);
            g2.drawLine(margem, base, margem + largura, base);
            g2.drawString(String.valueOf(maximo), 4, margem + 4);
            g2.drawString("0", 14, base);

            for (int i = 0; i < 26; i++) {
                int x = (int) (margem + i * larguraBarra + 2);
                int w = Math.max(4, (int) larguraBarra - 4);
                int hPresente = (int) Math.round(presentes[i] * (double) alturaUtil / maximo);
                int hAusente = (int) Math.round(ausentes[i] * (double) alturaUtil / maximo);

                g2.setColor(COR_PRESENTE);
                g2.fillRect(x, base - hPresente, w, hPresente);
                g2.setColor(COR_AUSENTE);
                g2.fillRect(x, base - hPresente - hAusente, w, hAusente);

                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf((char) ('A' + i)), x + Math.max(0, (w - 8) / 2), base + 14);
            }

            if (totalPalpites == 0) {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString("Ainda não há palpites registrados.", margem + 20, getHeight() / 2);
            }
        }
    }
}
