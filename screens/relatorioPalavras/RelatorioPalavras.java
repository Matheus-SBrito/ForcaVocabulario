package screens.relatorioPalavras;

import config.Central;
import config.PdfSimples;
import config.RelatorioPalavrasService;
import config.RelatorioPalavrasService.LinhaPalavra;
import screens.UtilScreens;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Relatório de palavras mais acertadas e mais erradas, com exportação em PDF
 * (requisito 16 - somente administrador).
 */
public class RelatorioPalavras extends JFrame {

    private final List<LinhaPalavra> maisAcertadas;
    private final List<LinhaPalavra> maisErradas;

    public RelatorioPalavras() {
        List<LinhaPalavra> todas = RelatorioPalavrasService.calcular(Central.obterInstancia());
        maisAcertadas = RelatorioPalavrasService.maisAcertadas(todas);
        maisErradas = RelatorioPalavrasService.maisErradas(todas);

        inicializarJanela();
        criarComponentes();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Relatório de Palavras");
        setSize(980, 620);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogo da Forca - Relatórios (Administrador)"));
        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(10, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        JLabel titulo = new JLabel("Palavras Mais Acertadas e Mais Erradas", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel tabelas = new JPanel(new GridLayout(1, 2, 25, 0));
        tabelas.setOpaque(false);
        tabelas.add(criarBloco("Mais acertadas", maisAcertadas, true));
        tabelas.add(criarBloco("Mais erradas", maisErradas, false));
        centro.add(tabelas, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        JButton btnPdf = new JButton("Exportar PDF");
        btnPdf.setPreferredSize(new Dimension(160, 38));
        btnPdf.addActionListener(e -> exportarPdf());
        rodape.add(btnPdf);

        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.setPreferredSize(new Dimension(160, 38));
        btnVoltar.addActionListener(e -> UtilScreens.voltarAoMenu(this));
        rodape.add(btnVoltar);
        add(rodape, BorderLayout.SOUTH);
    }

    private JPanel criarBloco(String titulo, List<LinhaPalavra> linhas, boolean acertos) {
        JPanel bloco = new JPanel(new BorderLayout(5, 8));
        bloco.setOpaque(false);

        JLabel sub = new JLabel(titulo, SwingConstants.CENTER);
        sub.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        bloco.add(sub, BorderLayout.NORTH);

        String[] colunas = {"POSIÇÃO", "PALAVRA", acertos ? "ACERTOS" : "ERROS"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        int pos = 1;
        for (LinhaPalavra l : linhas) {
            modelo.addRow(new Object[]{pos++ + "º", l.getPalavra(), acertos ? l.getAcertos() : l.getErros()});
        }

        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(26);
        tabela.setBackground(new Color(250, 240, 190));
        bloco.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return bloco;
    }

    private void exportarPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Salvar relatório em PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivo PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("relatorio_palavras.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = chooser.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".pdf")) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".pdf");
        }

        // Uma única tabela: palavra, acertos, erros e total, da mais jogada para a menos jogada.
        List<LinhaPalavra> todas = RelatorioPalavrasService.calcular(Central.obterInstancia());
        todas.sort((a, b) -> b.getTotal() != a.getTotal()
            ? Integer.compare(b.getTotal(), a.getTotal())
            : a.getPalavra().compareTo(b.getPalavra()));

        List<String[]> linhas = new ArrayList<>();
        for (LinhaPalavra l : todas) {
            linhas.add(new String[]{
                l.getPalavra(), String.valueOf(l.getAcertos()), String.valueOf(l.getErros()), String.valueOf(l.getTotal())
            });
        }

        try {
            PdfSimples.gerar(
                arquivo,
                "Relatório de Palavras - Jogo da Forca",
                "Acertos e erros por palavra, a partir do histórico de partidas finalizadas.",
                new String[]{"Palavra", "Acertos", "Erros", "Total de vezes"},
                new int[]{200, 90, 90, 115},
                linhas
            );
            JOptionPane.showMessageDialog(this, "Relatório exportado com sucesso:\n" + arquivo.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível gerar o PDF: " + ex.getMessage(),
                "Exportar PDF", JOptionPane.ERROR_MESSAGE);
        }
    }
}
