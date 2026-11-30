package screens.atualizarVcabulario;

import screens.UtilScreens;
import config.Central;
import config.Persistencia;
import config.VocabularioCsvService;
import config.VocabularioCsvService.ResultadoImportacao;
import config.tabelas_base.Administrador;
import config.tabelas_base.Usuario;
import config.tabelas_base.Vocabulo;
import screens.menuInicial.MenuInicial;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class AtualizarVocabulario extends JFrame {

    private JTextField campoPalavra;
    private JComboBox<String> seletorDificuldade;
    private JTextField campoDica;
    private JButton botaoAdicionar;
    private JButton botaoEditarDica;
    private JButton botaoImportarCsv;

    private JComboBox<String> filtroDificuldade;
    private JTable tabelaPalavras;
    private DefaultTableModel dadosTabela;
    private JButton botaoExcluir;
    private JButton botaoVoltar;

    private final Central central;
    private final Persistencia persistencia;
    private final boolean acessoPermitido;

    public AtualizarVocabulario() {
        this.persistencia = new Persistencia();
        this.central = Central.obterInstancia();

        Usuario logado = central.getUsuarioLogado();
        this.acessoPermitido = (logado instanceof Administrador);

        if (!acessoPermitido) {
            JOptionPane.showMessageDialog(
                null,
                "Acesso restrito: apenas o administrador pode atualizar a base de vocábulos.",
                "Acesso Negado",
                JOptionPane.ERROR_MESSAGE
            );
            SwingUtilities.invokeLater(() -> {
                dispose();
                MenuInicial.obterInstancia().setVisible(true);
            });
            return;
        }

        configurarJanela();
        criarComponentes();
        montarTela();
        configurarAcoes();
        atualizarLista();
    }

    public boolean isAcessoPermitido() {
        return acessoPermitido;
    }

    private void configurarJanela() {
        setTitle("Jogo da Forca - Atualizar Vocabulário (Administrador)");
        setSize(980, 620);
        UtilScreens.aoFecharVoltarAoMenu(this);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(254, 248, 205));
    }

    private void criarComponentes() {
        campoPalavra = new JTextField(16);
        campoDica = new JTextField(16);

        seletorDificuldade = new JComboBox<>(new String[]{"0 - Fácil", "1 - Médio", "2 - Difícil"});
        filtroDificuldade = new JComboBox<>(new String[]{"Todas", "Fácil", "Médio", "Difícil"});

        botaoAdicionar = new JButton("Cadastrar Palavra");
        botaoEditarDica = new JButton("Editar Dica da Selecionada");
        botaoImportarCsv = new JButton("Importar Arquivo CSV");
        botaoExcluir = new JButton("Excluir Selecionada");
        botaoVoltar = new JButton("Voltar");

        String[] colunas = {"PALAVRA", "DIFICULDADE", "DICA"};
        dadosTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaPalavras = new JTable(dadosTabela);
        tabelaPalavras.setRowHeight(26);
        tabelaPalavras.setBackground(new Color(250, 240, 190));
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
        topo.add(new JLabel("Jogo da Forca - Administração de Vocabulário"));
        return topo;
    }

    private JPanel criarCentro() {
        JPanel centro = new JPanel(new BorderLayout(10, 15));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(15, 25, 5, 25));

        JLabel titulo = new JLabel("Atualizar Base de Vocábulos", SwingConstants.CENTER);
        titulo.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        centro.add(titulo, BorderLayout.NORTH);

        JPanel colunasPainel = new JPanel(new GridLayout(1, 2, 20, 0));
        colunasPainel.setOpaque(false);
        colunasPainel.add(criarLadoEsquerdo());
        colunasPainel.add(criarLadoDireito());

        centro.add(colunasPainel, BorderLayout.CENTER);
        return centro;
    }

    private JPanel criarLadoEsquerdo() {
        JPanel esquerdo = new JPanel(new GridBagLayout());
        esquerdo.setBackground(new Color(250, 240, 190));
        esquerdo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 165, 110), 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel subtitulo = new JLabel("Importar CSV ou Gerenciar Palavra", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Comic Sans MS", Font.BOLD, 17));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        esquerdo.add(subtitulo, gbc);

        JLabel infoCsv = new JLabel(
            "<html>Formato CSV: <i>operação (0=cadastrar, 1=editar, 2=excluir), palavra, dificuldade (0=fácil, 1=médio, 2=difícil), dica</i></html>"
        );
        infoCsv.setFont(new Font("Arial", Font.PLAIN, 11));
        gbc.gridy = 1;
        esquerdo.add(infoCsv, gbc);

        gbc.gridy = 2;
        botaoImportarCsv.setPreferredSize(new Dimension(220, 38));
        botaoImportarCsv.setFont(new Font("Arial", Font.BOLD, 13));
        esquerdo.add(botaoImportarCsv, gbc);

        gbc.gridy = 3;
        esquerdo.add(new JSeparator(), gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 4;
        gbc.gridx = 0;
        esquerdo.add(new JLabel("Palavra:"), gbc);
        gbc.gridx = 1;
        esquerdo.add(campoPalavra, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        esquerdo.add(new JLabel("Dificuldade:"), gbc);
        gbc.gridx = 1;
        esquerdo.add(seletorDificuldade, gbc);

        gbc.gridy = 6;
        gbc.gridx = 0;
        esquerdo.add(new JLabel("Dica:"), gbc);
        gbc.gridx = 1;
        esquerdo.add(campoDica, gbc);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        botaoAdicionar.setPreferredSize(new Dimension(180, 34));
        esquerdo.add(botaoAdicionar, gbc);

        gbc.gridy = 8;
        botaoEditarDica.setPreferredSize(new Dimension(180, 34));
        esquerdo.add(botaoEditarDica, gbc);

        return esquerdo;
    }

    private JPanel criarLadoDireito() {
        JPanel direito = new JPanel(new BorderLayout(8, 10));
        direito.setOpaque(false);

        JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraFiltro.setOpaque(false);
        barraFiltro.add(new JLabel("Filtrar Dificuldade:"));
        barraFiltro.add(filtroDificuldade);

        direito.add(barraFiltro, BorderLayout.NORTH);
        direito.add(new JScrollPane(tabelaPalavras), BorderLayout.CENTER);

        JPanel acoesLista = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acoesLista.setOpaque(false);
        botaoExcluir.setPreferredSize(new Dimension(170, 34));
        acoesLista.add(botaoExcluir);

        direito.add(acoesLista, BorderLayout.SOUTH);
        return direito;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        rodape.setOpaque(false);
        botaoVoltar.setPreferredSize(new Dimension(150, 38));
        rodape.add(botaoVoltar);
        return rodape;
    }

    private void configurarAcoes() {
        botaoImportarCsv.addActionListener(e -> importarCsv());
        botaoAdicionar.addActionListener(e -> adicionarPalavra());
        botaoEditarDica.addActionListener(e -> editarDicaSelecionada());
        filtroDificuldade.addActionListener(e -> atualizarLista());
        botaoExcluir.addActionListener(e -> excluirPalavra());
        botaoVoltar.addActionListener(new ObservadorDoBotaoVoltar(this));

        tabelaPalavras.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tabelaPalavras.getSelectedRow();
                if (linha >= 0) {
                    campoPalavra.setText((String) dadosTabela.getValueAt(linha, 0));
                    campoDica.setText((String) dadosTabela.getValueAt(linha, 2));
                }
            }
        });
    }

    private void importarCsv() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecionar arquivo CSV de vocábulos");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos CSV (*.csv, *.txt)", "csv", "txt"));

        int escolha = seletor.showOpenDialog(this);
        if (escolha != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletor.getSelectedFile();
        try {
            ResultadoImportacao resultado = VocabularioCsvService.importar(arquivo, central);
            persistencia.salvarCentral(central);
            atualizarLista();
            exibirRelatorioImportacao(resultado);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Erro ao importar CSV: " + ex.getMessage(),
                "Importação CSV",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void exibirRelatorioImportacao(ResultadoImportacao resultado) {
        String relatorio = resultado.gerarRelatorioTexto();

        JTextArea areaTexto = new JTextArea(relatorio, 18, 62);
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(areaTexto);

        Object[] opcoes = {"Salvar Relatório", "Fechar"};
        int resp = JOptionPane.showOptionDialog(
            this,
            scroll,
            "Relatório da Importação CSV",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            opcoes,
            opcoes[1]
        );

        if (resp == 0) {
            JFileChooser salvar = new JFileChooser();
            salvar.setDialogTitle("Salvar relatório de importação");
            salvar.setSelectedFile(new File("relatorio_importacao_csv.txt"));
            if (salvar.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (PrintWriter out = new PrintWriter(salvar.getSelectedFile(), StandardCharsets.UTF_8)) {
                    out.print(relatorio);
                    JOptionPane.showMessageDialog(this, "Relatório salvo com sucesso.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao salvar relatório: " + ex.getMessage());
                }
            }
        }
    }

    private void adicionarPalavra() {
        String palavra = campoPalavra.getText().trim();
        String dica = campoDica.getText().trim();
        int dificuldade = seletorDificuldade.getSelectedIndex();

        if (palavra.isEmpty() || !palavra.matches("^[\\p{L}]+$")) {
            JOptionPane.showMessageDialog(this, "Digite uma palavra válida (apenas letras).");
            return;
        }
        if (dica.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite uma dica para a palavra.");
            return;
        }
        if (central.buscarVocabulo(palavra) != null) {
            JOptionPane.showMessageDialog(this, "Esta palavra já está cadastrada na base.");
            return;
        }

        central.adicionarVocabulo(new Vocabulo(palavra, dificuldade, dica));
        persistencia.salvarCentral(central);

        campoPalavra.setText("");
        campoDica.setText("");
        atualizarLista();
    }

    private void editarDicaSelecionada() {
        int linha = tabelaPalavras.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma palavra na tabela para editar a dica.");
            return;
        }

        String palavra = (String) dadosTabela.getValueAt(linha, 0);
        String novaDica = campoDica.getText().trim();
        if (novaDica.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a nova dica.");
            return;
        }

        Vocabulo vocabulo = central.buscarVocabulo(palavra);
        if (vocabulo == null) {
            JOptionPane.showMessageDialog(this, "Palavra não encontrada na base.");
            return;
        }

        // A dificuldade da palavra não pode ser alterada na edição.
        vocabulo.setDica(novaDica);
        persistencia.salvarCentral(central);
        atualizarLista();
        JOptionPane.showMessageDialog(this, "Dica atualizada (dificuldade mantida como " + vocabulo.getDescricaoDificuldade() + ").");
    }

    private void excluirPalavra() {
        int linha = tabelaPalavras.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma palavra na tabela para excluir.");
            return;
        }

        String palavra = (String) dadosTabela.getValueAt(linha, 0);
        central.removerVocabulo(palavra);
        persistencia.salvarCentral(central);
        atualizarLista();
    }

    private void atualizarLista() {
        dadosTabela.setRowCount(0);
        String filtro = (String) filtroDificuldade.getSelectedItem();

        for (Vocabulo v : central.copiaListaDeVocabulos()) {
            if (v == null) {
                continue;
            }
            String descDif = v.getDescricaoDificuldade();
            if (filtro != null && !"Todas".equals(filtro) && !filtro.equals(descDif)) {
                continue;
            }
            dadosTabela.addRow(new Object[]{v.getPalavra(), descDif, v.getDica()});
        }
    }
}
