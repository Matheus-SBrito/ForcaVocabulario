package screens.jogarSolo;

import config.Central;
import config.JogoForcaService;
import config.Persistencia;
import config.tabelas_base.Partida;
import config.tabelas_base.Partida.Palpite;
import config.tabelas_base.Usuario;
import config.tabelas_base.Vocabulo;
import screens.UtilScreens;
import screens.menuInicial.MenuInicial;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class JogarSolo extends JFrame {

    private static final int MAX_ERROS = 6;

    private final Central central;
    private final Persistencia persistencia;
    private final Usuario jogador;

    private JComboBox<String> comboDificuldade;
    private JButton btnIniciar;
    private JButton btnVoltar;

    private JLabel lblForcaImagem;
    private JLabel lblPalavra;
    private JLabel lblDica;
    private JLabel lblStatus;
    private JLabel lblErros;
    private final Map<Character, JButton> botoesLetras = new LinkedHashMap<>();

    private Vocabulo vocabuloAtual;
    private Partida partidaAtual;
    private final Set<Character> letrasTentadas = new HashSet<>();
    private final Set<Character> letrasCorretas = new HashSet<>();
    private int erros;
    private boolean emAndamento;

    public JogarSolo() {
        this.central = Central.obterInstancia();
        this.persistencia = new Persistencia();
        this.jogador = central.getUsuarioLogado();

        inicializarJanela();
        criarComponentes();
        configurarTecladoFisico();
        atualizarEstadoInicial();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Partida Solo");
        setSize(940, 650);
        UtilScreens.aoFechar(this, this::voltarAoMenu);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topo.setBackground(new Color(245, 240, 210));
        topo.add(new JLabel("Jogador: " + (jogador == null ? "Não autenticado" : jogador.getNomeDeUsuario())));
        topo.add(new JLabel(" | Dificuldade:"));

        comboDificuldade = new JComboBox<>(new String[]{"0 - Fácil", "1 - Médio", "2 - Difícil"});
        topo.add(comboDificuldade);

        btnIniciar = new JButton("Iniciar Partida");
        btnIniciar.addActionListener(e -> iniciarPartida());
        topo.add(btnIniciar);

        btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> voltarAoMenu());
        topo.add(btnVoltar);

        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(15, 10));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel painelEsquerdo = new JPanel(new BorderLayout());
        painelEsquerdo.setBackground(UtilScreens.AREIA);
        painelEsquerdo.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
        painelEsquerdo.setPreferredSize(new Dimension(320, 340));

        lblForcaImagem = new JLabel("", SwingConstants.CENTER);
        lblForcaImagem.setIcon(JogoForcaService.carregarImagemForca(0, 280));
        painelEsquerdo.add(lblForcaImagem, BorderLayout.CENTER);

        lblErros = new JLabel("Erros: 0 / " + MAX_ERROS, SwingConstants.CENTER);
        lblErros.setFont(new Font("Arial", Font.BOLD, 16));
        lblErros.setBorder(BorderFactory.createEmptyBorder(6, 6, 10, 6));
        painelEsquerdo.add(lblErros, BorderLayout.SOUTH);

        centro.add(painelEsquerdo, BorderLayout.WEST);

        JPanel painelDireito = new JPanel(new GridBagLayout());
        painelDireito.setBackground(UtilScreens.AREIA);
        painelDireito.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        lblStatus = new JLabel("Escolha a dificuldade e clique em Iniciar Partida.", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 15));
        gbc.gridy = 0;
        painelDireito.add(lblStatus, gbc);

        lblPalavra = new JLabel("_ _ _ _ _", SwingConstants.CENTER);
        lblPalavra.setFont(new Font("Monospaced", Font.BOLD, 34));
        gbc.gridy = 1;
        painelDireito.add(lblPalavra, gbc);

        lblDica = new JLabel("Dica: -", SwingConstants.CENTER);
        lblDica.setFont(new Font("Arial", Font.ITALIC, 15));
        gbc.gridy = 2;
        painelDireito.add(lblDica, gbc);

        centro.add(painelDireito, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel painelTeclado = new JPanel(new GridLayout(3, 9, 6, 6));
        painelTeclado.setOpaque(false);
        painelTeclado.setBorder(BorderFactory.createEmptyBorder(5, 25, 18, 25));

        for (char c = 'A'; c <= 'Z'; c++) {
            final char letra = c;
            JButton btn = new JButton(String.valueOf(letra));
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBackground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setEnabled(false);
            btn.addActionListener(e -> tentarLetra(letra));
            botoesLetras.put(letra, btn);
            painelTeclado.add(btn);
        }

        add(painelTeclado, BorderLayout.SOUTH);
    }

    private void configurarTecladoFisico() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!emAndamento) {
                    return;
                }
                char c = JogoForcaService.normalizarLetra(e.getKeyChar());
                if (c >= 'A' && c <= 'Z') {
                    tentarLetra(c);
                }
            }
        });
        setFocusable(true);
    }

    private void atualizarEstadoInicial() {
        if (jogador == null) {
            btnIniciar.setEnabled(false);
            lblStatus.setText("Nenhum jogador autenticado.");
        } else if (central.copiaListaDeVocabulos().isEmpty()) {
            btnIniciar.setEnabled(false);
            lblStatus.setText("Não há palavras cadastradas. Peça ao administrador para importar o vocabulário.");
        }
    }

    private void iniciarPartida() {
        if (jogador == null) {
            JOptionPane.showMessageDialog(this, "É necessário estar autenticado para jogar.");
            return;
        }

        if (central.copiaListaDeVocabulos().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Não há palavras cadastradas na plataforma. Não é possível jogar.",
                "Base de Vocábulos Vazia",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int dificuldade = comboDificuldade.getSelectedIndex();
        Vocabulo sorteado = central.sortearVocabuloSolo(dificuldade, jogador);

        if (sorteado == null) {
            JOptionPane.showMessageDialog(
                this,
                "Não há palavras disponíveis nesta dificuldade que você ainda não tenha visualizado.",
                "Sem Palavras Disponíveis",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        this.vocabuloAtual = sorteado;
        this.letrasTentadas.clear();
        this.letrasCorretas.clear();
        this.erros = 0;
        this.emAndamento = true;

        this.partidaAtual = new Partida(jogador, sorteado.getPalavra());
        this.partidaAtual.setModoDeJogo(Partida.TIPO_SOLO);
        this.partidaAtual.setNivelDificuldade(dificuldade);
        this.partidaAtual.setDica(sorteado.getDica());
        this.partidaAtual.registrarLog(
            "Partida solo iniciada por " + jogador.getNomeDeUsuario()
                + " | Dificuldade: " + sorteado.getDescricaoDificuldade()
                + " | Palavra: " + sorteado.getPalavra()
        );

        // Garante que o jogador nunca visualize a mesma palavra novamente.
        central.registrarPalavraVista(jogador, sorteado.getPalavra());
        persistencia.salvarCentral(central);

        comboDificuldade.setEnabled(false);
        btnIniciar.setEnabled(false);

        for (JButton btn : botoesLetras.values()) {
            btn.setEnabled(true);
            btn.setBackground(Color.WHITE);
        }

        atualizarTelaJogo();
        lblStatus.setText("Partida em andamento! Escolha uma letra.");
        requestFocusInWindow();
    }

    private void tentarLetra(char letraBruta) {
        if (!emAndamento || vocabuloAtual == null) {
            return;
        }

        char letra = JogoForcaService.normalizarLetra(letraBruta);
        if (letrasTentadas.contains(letra)) {
            return;
        }

        letrasTentadas.add(letra);
        partidaAtual.getLetrasTentadas().add(letra);

        JButton btn = botoesLetras.get(letra);
        boolean acertou = JogoForcaService.palavraContemLetra(vocabuloAtual.getPalavra(), letra);
        partidaAtual.adicionarPalpite(new Palpite(jogador, letra, acertou));

        if (acertou) {
            letrasCorretas.add(letra);
            if (btn != null) {
                btn.setBackground(new Color(170, 235, 170));
                btn.setEnabled(false);
            }
            partidaAtual.registrarLog(jogador.getNomeDeUsuario() + " acertou a letra '" + letra + "'.");
            lblStatus.setText("Boa! A letra '" + letra + "' está na palavra.");
        } else {
            erros++;
            if (btn != null) {
                btn.setBackground(new Color(245, 170, 170));
                btn.setEnabled(false);
            }
            partidaAtual.registrarLog(jogador.getNomeDeUsuario() + " errou a letra '" + letra + "' (" + erros + "/" + MAX_ERROS + ").");
            lblStatus.setText("Letra '" + letra + "' não está na palavra.");
        }

        atualizarTelaJogo();

        if (JogoForcaService.palavraCompleta(vocabuloAtual.getPalavra(), letrasCorretas)) {
            finalizarPartida(true);
        } else if (erros >= MAX_ERROS) {
            finalizarPartida(false);
        }
    }

    private void atualizarTelaJogo() {
        lblForcaImagem.setIcon(JogoForcaService.carregarImagemForca(erros, 280));
        lblErros.setText("Erros: " + erros + " / " + MAX_ERROS);
        lblPalavra.setText(JogoForcaService.mascararPalavra(vocabuloAtual.getPalavra(), letrasCorretas));
        lblDica.setText("Dica (" + vocabuloAtual.getDescricaoDificuldade() + "): " + vocabuloAtual.getDica());
    }

    private void finalizarPartida(boolean vitoria) {
        emAndamento = false;
        for (JButton btn : botoesLetras.values()) {
            btn.setEnabled(false);
        }

        int pontos = JogoForcaService.calcularPontuacao(
            vocabuloAtual.getPalavra(),
            vocabuloAtual.getNivelDificuldade(),
            erros,
            vitoria
        );

        partidaAtual.setErros(erros);
        partidaAtual.setVitoria(vitoria);
        partidaAtual.setFinalizada(true);
        partidaAtual.setPontos(pontos);
        partidaAtual.definirPontosJogador(jogador, pontos);
        partidaAtual.setVencedorNome(vitoria ? jogador.getNomeDeUsuario() : null);
        partidaAtual.registrarLog(
            (vitoria ? "Vitória! " : "Derrota! ") + "Pontuação final: " + pontos
        );

        central.registrarPartida(partidaAtual);
        persistencia.salvarCentral(central);

        comboDificuldade.setEnabled(true);
        btnIniciar.setEnabled(true);

        lblPalavra.setText(vocabuloAtual.getPalavra().replace("", " ").trim());
        lblStatus.setText(vitoria
            ? "Você venceu! Pontuação obtida: " + pontos
            : "Você perdeu! A palavra era " + vocabuloAtual.getPalavra() + " (" + pontos + " pts).");

        JOptionPane.showMessageDialog(
            this,
            (vitoria ? "Parabéns, você acertou a palavra!\n" : "Fim de jogo! Você atingiu 6 erros.\n")
                + "Palavra: " + vocabuloAtual.getPalavra() + "\n"
                + "Erros: " + erros + "\n"
                + "Pontuação: " + pontos + " pontos",
            vitoria ? "Vitória!" : "Derrota",
            vitoria ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
    }

    private void voltarAoMenu() {
        if (emAndamento) {
            int opc = JOptionPane.showConfirmDialog(
                this,
                "Há uma partida em andamento. Deseja realmente sair?",
                "Confirmar saída",
                JOptionPane.YES_NO_OPTION
            );
            if (opc != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        MenuInicial menu = MenuInicial.obterInstancia();
        menu.atualizarParaUsuarioLogado();
        menu.setVisible(true);
    }
}
