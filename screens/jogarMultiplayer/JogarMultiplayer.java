package screens.jogarMultiplayer;

import config.Central;
import config.JogoForcaService;
import config.Persistencia;
import config.tabelas_base.Jogador;
import config.tabelas_base.Partida;
import config.tabelas_base.Partida.Palpite;
import config.tabelas_base.Partida.SubPartida;
import config.tabelas_base.Usuario;
import config.tabelas_base.Vocabulo;
import screens.UtilScreens;
import screens.menuInicial.MenuInicial;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class JogarMultiplayer extends JFrame {

    private static final int MAX_ERROS = 6;

    private final Central central;
    private final Persistencia persistencia;
    private final Usuario jogador1;
    private Usuario jogador2;

    // Painel de preparação (seleção e autenticação do oponente)
    private JComboBox<Usuario> comboOponente;
    private JTextField campoLoginOponente;
    private JPasswordField campoSenhaOponente;
    private JComboBox<String> comboDificuldade;
    private JButton btnIniciarConfronto;
    private JButton btnVoltar;

    // Painel do jogo
    private JLabel lblSubPartida;
    private JLabel lblPlacar;
    private JLabel lblVez;
    private JLabel lblForcaImagem;
    private JLabel lblErros;
    private JLabel lblPalavra;
    private JLabel lblDica;
    private JLabel lblStatus;
    private final Map<Character, JButton> botoesLetras = new LinkedHashMap<>();

    // Estado do confronto
    private Partida partidaPrincipal;
    private List<Vocabulo> palavrasConfronto;
    private int indiceSubPartida; // 0 ou 1
    private SubPartida subAtual;
    private Usuario iniciadorSubAtual;
    private Usuario segundoSubAtual;
    private Usuario jogadorDaVez;

    private final Set<Character> letrasTentadas = new HashSet<>();
    private final Set<Character> letrasCorretas = new HashSet<>();
    private int errosTotaisSub;
    private int errosJ1Sub;
    private int errosJ2Sub;
    private int palpitesJ1Sub;
    private int palpitesJ2Sub;
    private int totalPontosJ1;
    private int totalPontosJ2;
    private boolean emAndamento;

    public JogarMultiplayer() {
        this.central = Central.obterInstancia();
        this.persistencia = new Persistencia();
        this.jogador1 = central.getUsuarioLogado();

        inicializarJanela();
        criarComponentes();
        carregarOponentes();
        configurarTecladoFisico();
    }

    private void inicializarJanela() {
        setTitle("Jogo da Forca - Partida Competitiva (Multiplayer)");
        setSize(1020, 700);
        UtilScreens.aoFechar(this, this::voltarAoMenu);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilScreens.AMARELO_CLARO);
    }

    private void criarComponentes() {
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setBackground(new Color(245, 240, 210));
        topo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        topo.add(new JLabel("Jogador 1: " + (jogador1 == null ? "-" : jogador1.getNomeDeUsuario())), g);

        g.gridx = 1;
        topo.add(new JLabel("Oponente:"), g);

        g.gridx = 2;
        comboOponente = new JComboBox<>();
        comboOponente.setPreferredSize(new Dimension(150, 24));
        topo.add(comboOponente, g);

        g.gridx = 3;
        topo.add(new JLabel("Login/E-mail oponente:"), g);

        g.gridx = 4;
        campoLoginOponente = new JTextField(12);
        topo.add(campoLoginOponente, g);

        g.gridx = 5;
        topo.add(new JLabel("Senha oponente:"), g);

        g.gridx = 6;
        campoSenhaOponente = new JPasswordField(10);
        topo.add(campoSenhaOponente, g);

        g.gridx = 0; g.gridy = 1;
        topo.add(new JLabel("Dificuldade:"), g);

        g.gridx = 1;
        comboDificuldade = new JComboBox<>(new String[]{"0 - Fácil", "1 - Médio", "2 - Difícil"});
        topo.add(comboDificuldade, g);

        g.gridx = 2; g.gridwidth = 2;
        btnIniciarConfronto = new JButton("Autenticar Oponente e Iniciar");
        btnIniciarConfronto.addActionListener(e -> iniciarConfronto());
        topo.add(btnIniciarConfronto, g);

        g.gridx = 4; g.gridwidth = 1;
        btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> voltarAoMenu());
        topo.add(btnVoltar, g);

        add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(15, 10));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JPanel barraInfo = new JPanel(new GridLayout(1, 3, 10, 0));
        barraInfo.setOpaque(false);
        lblSubPartida = new JLabel("Confronto não iniciado", SwingConstants.LEFT);
        lblSubPartida.setFont(new Font("Arial", Font.BOLD, 14));
        lblVez = new JLabel("Vez de: -", SwingConstants.CENTER);
        lblVez.setFont(new Font("Arial", Font.BOLD, 15));
        lblPlacar = new JLabel("Placar: 0 x 0", SwingConstants.RIGHT);
        lblPlacar.setFont(new Font("Arial", Font.BOLD, 14));
        barraInfo.add(lblSubPartida);
        barraInfo.add(lblVez);
        barraInfo.add(lblPlacar);
        centro.add(barraInfo, BorderLayout.NORTH);

        JPanel painelEsquerdo = new JPanel(new BorderLayout());
        painelEsquerdo.setBackground(UtilScreens.AREIA);
        painelEsquerdo.setBorder(BorderFactory.createLineBorder(UtilScreens.PRETO));
        painelEsquerdo.setPreferredSize(new Dimension(320, 340));

        lblForcaImagem = new JLabel("", SwingConstants.CENTER);
        lblForcaImagem.setIcon(JogoForcaService.carregarImagemForca(0, 270));
        painelEsquerdo.add(lblForcaImagem, BorderLayout.CENTER);

        lblErros = new JLabel("Erros na rodada: 0 / " + MAX_ERROS, SwingConstants.CENTER);
        lblErros.setFont(new Font("Arial", Font.BOLD, 15));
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

        lblStatus = new JLabel("Selecione o oponente, peça para ele digitar login e senha, e inicie.", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 14));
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
        painelTeclado.setBorder(BorderFactory.createEmptyBorder(5, 25, 16, 25));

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

    private void carregarOponentes() {
        comboOponente.removeAllItems();
        if (jogador1 == null) {
            btnIniciarConfronto.setEnabled(false);
            return;
        }

        int count = 0;
        for (Usuario u : central.copiaListaDeJogadores()) {
            if (!(u instanceof Jogador) || !u.isAtivo()) {
                continue;
            }
            if (u.equals(jogador1)) {
                continue;
            }
            comboOponente.addItem(u);
            count++;
        }

        if (count == 0) {
            btnIniciarConfronto.setEnabled(false);
            lblStatus.setText("Não há outros jogadores ativos cadastrados para enfrentar.");
        }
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

    private void iniciarConfronto() {
        if (jogador1 == null) {
            aviso("Nenhum jogador autenticado.");
            return;
        }

        Usuario escolhido = (Usuario) comboOponente.getSelectedItem();
        if (escolhido == null) {
            aviso("Selecione um oponente na lista.");
            return;
        }

        String loginOp = campoLoginOponente.getText().trim();
        String senhaOp = new String(campoSenhaOponente.getPassword()).trim();

        if (loginOp.isEmpty() || senhaOp.isEmpty()) {
            aviso("O oponente deve informar seu login/e-mail e senha para confirmar presença.");
            return;
        }

        Usuario autenticadoOp = central.recuperarJogador(loginOp);
        if (autenticadoOp == null || !autenticadoOp.equals(escolhido)) {
            JOptionPane.showMessageDialog(
                this,
                "As credenciais informadas não correspondem ao oponente selecionado.",
                "Autenticação do Oponente",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!autenticadoOp.isAtivo()) {
            aviso("A conta do oponente está inativa.");
            return;
        }

        if (autenticadoOp.getSenha() == null || !autenticadoOp.getSenha().equals(senhaOp)) {
            JOptionPane.showMessageDialog(
                this,
                "Senha do oponente incorreta.",
                "Autenticação do Oponente",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int dificuldade = comboDificuldade.getSelectedIndex();
        List<Vocabulo> par = central.sortearVocabulosCompetitivo(dificuldade, jogador1, autenticadoOp);
        if (par == null || par.size() < 2) {
            aviso(
                "Não há duas palavras disponíveis com a dificuldade selecionada e o mesmo número de letras "
                    + "que ambos os jogadores ainda não tenham visualizado."
            );
            return;
        }

        this.jogador2 = autenticadoOp;
        this.palavrasConfronto = par;
        this.totalPontosJ1 = 0;
        this.totalPontosJ2 = 0;
        this.indiceSubPartida = 0;

        ArrayList<Usuario> participantes = new ArrayList<>();
        participantes.add(jogador1);
        participantes.add(jogador2);

        this.partidaPrincipal = new Partida(participantes, par.get(0).getPalavra(), Partida.TIPO_COMPETITIVA);
        this.partidaPrincipal.setNivelDificuldade(dificuldade);
        this.partidaPrincipal.adicionarPalavraUtilizada(par.get(0).getPalavra());
        this.partidaPrincipal.adicionarPalavraUtilizada(par.get(1).getPalavra());
        this.partidaPrincipal.registrarLog(
            "Confronto competitivo iniciado: " + jogador1.getNomeDeUsuario()
                + " vs " + jogador2.getNomeDeUsuario()
                + " | Dificuldade: " + Vocabulo.descricaoDificuldade(dificuldade)
        );

        // Marca ambas as palavras como vistas por ambos os jogadores
        for (Vocabulo v : par) {
            central.registrarPalavraVista(jogador1, v.getPalavra());
            central.registrarPalavraVista(jogador2, v.getPalavra());
        }
        persistencia.salvarCentral(central);

        campoSenhaOponente.setText("");
        comboOponente.setEnabled(false);
        campoLoginOponente.setEnabled(false);
        campoSenhaOponente.setEnabled(false);
        comboDificuldade.setEnabled(false);
        btnIniciarConfronto.setEnabled(false);

        iniciarSubPartida(0);
    }

    private void iniciarSubPartida(int indice) {
        this.indiceSubPartida = indice;
        Vocabulo voc = palavrasConfronto.get(indice);

        this.iniciadorSubAtual = (indice == 0) ? jogador1 : jogador2;
        this.segundoSubAtual = (indice == 0) ? jogador2 : jogador1;
        this.jogadorDaVez = iniciadorSubAtual;

        this.subAtual = new SubPartida(indice + 1, voc, iniciadorSubAtual);
        this.subAtual.registrarLog(
            "Sub-partida " + (indice + 1) + " iniciada por " + iniciadorSubAtual.getNomeDeUsuario()
                + " | Palavra: " + voc.getPalavra()
        );

        this.letrasTentadas.clear();
        this.letrasCorretas.clear();
        this.errosTotaisSub = 0;
        this.errosJ1Sub = 0;
        this.errosJ2Sub = 0;
        this.palpitesJ1Sub = 0;
        this.palpitesJ2Sub = 0;
        this.emAndamento = true;

        for (JButton btn : botoesLetras.values()) {
            btn.setEnabled(true);
            btn.setBackground(Color.WHITE);
        }

        atualizarTelaSubPartida();
        lblStatus.setText(
            "Sub-partida " + (indice + 1) + " iniciada! "
                + jogadorDaVez.getNomeDeUsuario() + " começa jogando."
        );
        requestFocusInWindow();
    }

    private void tentarLetra(char letraBruta) {
        if (!emAndamento || subAtual == null) {
            return;
        }

        char letra = JogoForcaService.normalizarLetra(letraBruta);
        if (letrasTentadas.contains(letra)) {
            return;
        }

        letrasTentadas.add(letra);
        subAtual.getLetrasTentadas().add(letra);

        if (jogadorDaVez.equals(jogador1)) {
            palpitesJ1Sub++;
        } else {
            palpitesJ2Sub++;
        }

        boolean acertou = JogoForcaService.palavraContemLetra(subAtual.getPalavra(), letra);
        Palpite palpite = new Palpite(jogadorDaVez, letra, acertou);
        subAtual.getPalpites().add(palpite);
        partidaPrincipal.adicionarPalpite(palpite);

        JButton btn = botoesLetras.get(letra);
        if (acertou) {
            letrasCorretas.add(letra);
            if (btn != null) {
                btn.setBackground(new Color(170, 235, 170));
                btn.setEnabled(false);
            }
            subAtual.registrarLog(jogadorDaVez.getNomeDeUsuario() + " acertou '" + letra + "' e continua jogando.");
            lblStatus.setText(jogadorDaVez.getNomeDeUsuario() + " acertou '" + letra + "'! Continua na vez.");
        } else {
            errosTotaisSub++;
            if (jogadorDaVez.equals(jogador1)) {
                errosJ1Sub++;
            } else {
                errosJ2Sub++;
            }
            if (btn != null) {
                btn.setBackground(new Color(245, 170, 170));
                btn.setEnabled(false);
            }
            subAtual.registrarLog(
                jogadorDaVez.getNomeDeUsuario() + " errou '" + letra + "' (" + errosTotaisSub + "/" + MAX_ERROS + ")."
            );

            // Passa a vez ao errar (se ainda não atingiu o máximo de erros)
            if (errosTotaisSub < MAX_ERROS) {
                jogadorDaVez = jogadorDaVez.equals(jogador1) ? jogador2 : jogador1;
                lblStatus.setText("Errou '" + letra + "'! A vez passou para " + jogadorDaVez.getNomeDeUsuario() + ".");
            }
        }

        atualizarTelaSubPartida();

        if (JogoForcaService.palavraCompleta(subAtual.getPalavra(), letrasCorretas)) {
            finalizarSubPartida(true);
        } else if (errosTotaisSub >= MAX_ERROS) {
            finalizarSubPartida(false);
        }
    }

    private void atualizarTelaSubPartida() {
        lblSubPartida.setText("Sub-partida " + (indiceSubPartida + 1) + " de 2");
        lblVez.setText("Vez de: " + (jogadorDaVez == null ? "-" : jogadorDaVez.getNomeDeUsuario()));
        lblPlacar.setText(
            jogador1.getNomeDeUsuario() + ": " + totalPontosJ1
                + "  |  " + jogador2.getNomeDeUsuario() + ": " + totalPontosJ2
        );
        lblForcaImagem.setIcon(JogoForcaService.carregarImagemForca(errosTotaisSub, 270));
        lblErros.setText("Erros na rodada: " + errosTotaisSub + " / " + MAX_ERROS);
        lblPalavra.setText(JogoForcaService.mascararPalavra(subAtual.getPalavra(), letrasCorretas));
        lblDica.setText("Dica (" + Vocabulo.descricaoDificuldade(subAtual.getNivelDificuldade()) + "): " + subAtual.getDica());
    }

    private void finalizarSubPartida(boolean palavraDescoberta) {
        emAndamento = false;
        for (JButton btn : botoesLetras.values()) {
            btn.setEnabled(false);
        }

        int ptsSubJ1 = 0;
        int ptsSubJ2 = 0;

        subAtual.setErrosTotais(errosTotaisSub);
        subAtual.setVitoria(palavraDescoberta);

        if (palavraDescoberta) {
            Usuario vencedorSub = jogadorDaVez;
            subAtual.setJogadorVencedorNome(vencedorSub.getNomeDeUsuario());

            int errosVencedor = vencedorSub.equals(jogador1) ? errosJ1Sub : errosJ2Sub;
            int pontosVencedor = JogoForcaService.calcularPontuacao(
                subAtual.getPalavra(),
                subAtual.getNivelDificuldade(),
                errosVencedor,
                true
            );

            if (vencedorSub.equals(jogador1)) {
                ptsSubJ1 = pontosVencedor;
            } else {
                ptsSubJ2 = pontosVencedor;
            }

            // Regra: se o 2º jogador não teve a chance de dizer uma letra, receberá 100 pontos.
            int palpitesSegundo = segundoSubAtual.equals(jogador1) ? palpitesJ1Sub : palpitesJ2Sub;
            if (palpitesSegundo == 0) {
                if (segundoSubAtual.equals(jogador1)) {
                    ptsSubJ1 = 100;
                } else {
                    ptsSubJ2 = 100;
                }
                subAtual.registrarLog(
                    segundoSubAtual.getNomeDeUsuario()
                        + " não teve chance de dar palpite e recebeu 100 pontos."
                );
            }

            subAtual.registrarLog(
                "Vencedor da sub-partida: " + vencedorSub.getNomeDeUsuario()
                    + " (" + pontosVencedor + " pts)."
            );
        } else {
            subAtual.setJogadorVencedorNome(null);
            subAtual.registrarLog("Sub-partida encerrada por limite de 6 erros sem vencedor.");
        }

        subAtual.getPontosPorJogador().put(jogador1.getNomeDeUsuario(), ptsSubJ1);
        subAtual.getPontosPorJogador().put(jogador2.getNomeDeUsuario(), ptsSubJ2);

        totalPontosJ1 += ptsSubJ1;
        totalPontosJ2 += ptsSubJ2;

        partidaPrincipal.adicionarSubPartida(subAtual);
        atualizarTelaSubPartida();
        lblPalavra.setText(subAtual.getPalavra().replace("", " ").trim());

        String resumoSub = "Fim da Sub-partida " + (indiceSubPartida + 1) + "!\n"
            + "Palavra: " + subAtual.getPalavra() + "\n"
            + (palavraDescoberta ? "Vencedor da rodada: " + subAtual.getJogadorVencedorNome() : "Limite de 6 erros atingido.") + "\n"
            + jogador1.getNomeDeUsuario() + ": +" + ptsSubJ1 + " pts\n"
            + jogador2.getNomeDeUsuario() + ": +" + ptsSubJ2 + " pts";

        JOptionPane.showMessageDialog(this, resumoSub, "Resultado da Sub-partida", JOptionPane.INFORMATION_MESSAGE);

        if (indiceSubPartida == 0) {
            iniciarSubPartida(1);
        } else {
            finalizarConfronto();
        }
    }

    private void finalizarConfronto() {
        int ptsCompJ1;
        int ptsCompJ2;
        String textoResultado;

        if (totalPontosJ1 > totalPontosJ2) {
            ptsCompJ1 = 3;
            ptsCompJ2 = 0;
            partidaPrincipal.setVitoria(true);
            partidaPrincipal.setEmpate(false);
            partidaPrincipal.setVencedorNome(jogador1.getNomeDeUsuario());
            textoResultado = "Vencedor do confronto: " + jogador1.getNomeDeUsuario() + " (+3 pts no ranque competitivo)";
        } else if (totalPontosJ2 > totalPontosJ1) {
            ptsCompJ1 = 0;
            ptsCompJ2 = 3;
            partidaPrincipal.setVitoria(true);
            partidaPrincipal.setEmpate(false);
            partidaPrincipal.setVencedorNome(jogador2.getNomeDeUsuario());
            textoResultado = "Vencedor do confronto: " + jogador2.getNomeDeUsuario() + " (+3 pts no ranque competitivo)";
        } else {
            ptsCompJ1 = 1;
            ptsCompJ2 = 1;
            partidaPrincipal.setVitoria(false);
            partidaPrincipal.setEmpate(true);
            partidaPrincipal.setVencedorNome(null);
            textoResultado = "Empate! Ambos recebem +1 ponto no ranque competitivo.";
        }

        partidaPrincipal.definirPontosJogador(jogador1, totalPontosJ1);
        partidaPrincipal.definirPontosJogador(jogador2, totalPontosJ2);
        partidaPrincipal.definirPontosCompetitivosJogador(jogador1, ptsCompJ1);
        partidaPrincipal.definirPontosCompetitivosJogador(jogador2, ptsCompJ2);
        partidaPrincipal.setPontos(Math.max(totalPontosJ1, totalPontosJ2));
        partidaPrincipal.setFinalizada(true);
        partidaPrincipal.registrarLog(
            "Confronto finalizado | " + jogador1.getNomeDeUsuario() + ": " + totalPontosJ1
                + " pts | " + jogador2.getNomeDeUsuario() + ": " + totalPontosJ2
                + " pts | " + textoResultado
        );

        central.registrarPartida(partidaPrincipal);
        persistencia.salvarCentral(central);

        lblStatus.setText(textoResultado);

        JOptionPane.showMessageDialog(
            this,
            "Placar Final do Confronto:\n"
                + jogador1.getNomeDeUsuario() + ": " + totalPontosJ1 + " pontos (" + ptsCompJ1 + " pts no ranque)\n"
                + jogador2.getNomeDeUsuario() + ": " + totalPontosJ2 + " pontos (" + ptsCompJ2 + " pts no ranque)\n\n"
                + textoResultado,
            "Confronto Finalizado",
            JOptionPane.INFORMATION_MESSAGE
        );

        comboOponente.setEnabled(true);
        campoLoginOponente.setEnabled(true);
        campoSenhaOponente.setEnabled(true);
        comboDificuldade.setEnabled(true);
        btnIniciarConfronto.setEnabled(true);
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Partida Competitiva", JOptionPane.WARNING_MESSAGE);
    }

    private void voltarAoMenu() {
        if (emAndamento) {
            int opc = JOptionPane.showConfirmDialog(
                this,
                "Há um confronto em andamento. Deseja realmente sair?",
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
