package config.tabelas_base;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Partida {

    public static final String TIPO_SOLO = "Solo";
    public static final String TIPO_COMPETITIVA = "Competitiva";

    public static class Palpite {
        private String jogadorIdentificador;
        private String jogadorNome;
        private char letra;
        private boolean presenteNaPalavra;
        private LocalDateTime dataHora;

        public Palpite() {}

        public Palpite(Usuario jogador, char letra, boolean presenteNaPalavra) {
            this.jogadorIdentificador = chaveUsuario(jogador);
            this.jogadorNome = jogador == null ? "" : jogador.getNomeDeUsuario();
            this.letra = Character.toUpperCase(letra);
            this.presenteNaPalavra = presenteNaPalavra;
            this.dataHora = LocalDateTime.now();
        }

        public String getJogadorIdentificador() { return jogadorIdentificador; }
        public String getJogadorNome() { return jogadorNome; }
        public char getLetra() { return letra; }
        public boolean isPresenteNaPalavra() { return presenteNaPalavra; }
        public LocalDateTime getDataHora() { return dataHora; }
    }

    public static class SubPartida {
        private int numeroSubPartida;
        private String palavra;
        private String dica;
        private int nivelDificuldade;
        private String jogadorIniciadorNome;
        private String jogadorVencedorNome;
        private int errosTotais;
        private boolean vitoria;
        private ArrayList<Character> letrasTentadas = new ArrayList<>();
        private ArrayList<Palpite> palpites = new ArrayList<>();
        private ArrayList<String> logs = new ArrayList<>();
        private Map<String, Integer> pontosPorJogador = new LinkedHashMap<>();

        public SubPartida() {}

        public SubPartida(int numeroSubPartida, Vocabulo vocabulo, Usuario iniciador) {
            this.numeroSubPartida = numeroSubPartida;
            this.palavra = vocabulo == null ? "" : vocabulo.getPalavra();
            this.dica = vocabulo == null ? "" : vocabulo.getDica();
            this.nivelDificuldade = vocabulo == null ? 0 : vocabulo.getNivelDificuldade();
            this.jogadorIniciadorNome = iniciador == null ? "" : iniciador.getNomeDeUsuario();
        }

        private Object readResolve() {
            if (letrasTentadas == null) letrasTentadas = new ArrayList<>();
            if (palpites == null) palpites = new ArrayList<>();
            if (logs == null) logs = new ArrayList<>();
            if (pontosPorJogador == null) pontosPorJogador = new LinkedHashMap<>();
            return this;
        }

        public int getNumeroSubPartida() { return numeroSubPartida; }
        public void setNumeroSubPartida(int numeroSubPartida) { this.numeroSubPartida = numeroSubPartida; }

        public String getPalavra() { return palavra; }
        public void setPalavra(String palavra) { this.palavra = palavra; }

        public String getDica() { return dica; }
        public void setDica(String dica) { this.dica = dica; }

        public int getNivelDificuldade() { return nivelDificuldade; }
        public void setNivelDificuldade(int nivelDificuldade) { this.nivelDificuldade = nivelDificuldade; }

        public String getJogadorIniciadorNome() { return jogadorIniciadorNome; }
        public void setJogadorIniciadorNome(String jogadorIniciadorNome) { this.jogadorIniciadorNome = jogadorIniciadorNome; }

        public String getJogadorVencedorNome() { return jogadorVencedorNome; }
        public void setJogadorVencedorNome(String jogadorVencedorNome) { this.jogadorVencedorNome = jogadorVencedorNome; }

        public int getErrosTotais() { return errosTotais; }
        public void setErrosTotais(int errosTotais) { this.errosTotais = errosTotais; }

        public boolean isVitoria() { return vitoria; }
        public void setVitoria(boolean vitoria) { this.vitoria = vitoria; }

        public ArrayList<Character> getLetrasTentadas() { return letrasTentadas; }
        public ArrayList<Palpite> getPalpites() { return palpites; }
        public ArrayList<String> getLogs() { return logs; }
        public Map<String, Integer> getPontosPorJogador() { return pontosPorJogador; }

        public void registrarLog(String mensagem) {
            if (mensagem != null && !mensagem.trim().isEmpty()) {
                logs.add(mensagem.trim());
            }
        }
    }

    private ArrayList<Usuario> jogadores = new ArrayList<>();
    private String palavra;
    private ArrayList<String> palavrasUtilizadas = new ArrayList<>();
    private int nivelDificuldade;
    private String dica;
    private ArrayList<Character> letrasTentadas = new ArrayList<>();
    private ArrayList<Palpite> palpites = new ArrayList<>();
    private ArrayList<String> logs = new ArrayList<>();
    private Map<String, Integer> pontosPorJogador = new LinkedHashMap<>();
    private Map<String, Integer> pontosCompetitivosPorJogador = new LinkedHashMap<>();
    private ArrayList<SubPartida> subPartidas = new ArrayList<>();

    private int erros;
    private int maxErros = 6;
    private int pontos;

    private boolean vitoria;
    private boolean empate;
    private boolean finalizada;
    private String vencedorNome;

    private LocalDateTime dataHora;
    private String modoDeJogo = TIPO_SOLO;

    public Partida(Usuario jogador, String palavra) {
        jogadores.add(jogador);
        this.palavra = palavra;
        if (palavra != null && !palavra.trim().isEmpty()) {
            this.palavrasUtilizadas.add(palavra.trim().toUpperCase());
        }
        this.dataHora = LocalDateTime.now();
    }

    public Partida(ArrayList<Usuario> jogadores, String palavra, String modoDeJogo) {
        this.jogadores = new ArrayList<>(jogadores);
        this.palavra = palavra;
        if (palavra != null && !palavra.trim().isEmpty()) {
            this.palavrasUtilizadas.add(palavra.trim().toUpperCase());
        }
        this.modoDeJogo = modoDeJogo;
        this.dataHora = LocalDateTime.now();
    }

    public Partida() {
        this.dataHora = LocalDateTime.now();
    }

    private Object readResolve() {
        if (jogadores == null) jogadores = new ArrayList<>();
        if (palavrasUtilizadas == null) palavrasUtilizadas = new ArrayList<>();
        if (letrasTentadas == null) letrasTentadas = new ArrayList<>();
        if (palpites == null) palpites = new ArrayList<>();
        if (logs == null) logs = new ArrayList<>();
        if (pontosPorJogador == null) pontosPorJogador = new LinkedHashMap<>();
        if (pontosCompetitivosPorJogador == null) pontosCompetitivosPorJogador = new LinkedHashMap<>();
        if (subPartidas == null) subPartidas = new ArrayList<>();
        if (modoDeJogo == null || modoDeJogo.trim().isEmpty()) modoDeJogo = TIPO_SOLO;
        if (maxErros <= 0) maxErros = 6;
        return this;
    }

    public static String chaveUsuario(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        if (usuario.getEmail() != null && !usuario.getEmail().trim().isEmpty()) {
            return usuario.getEmail().trim().toLowerCase(Locale.ROOT);
        }
        if (usuario.getNomeDeUsuario() != null && !usuario.getNomeDeUsuario().trim().isEmpty()) {
            return usuario.getNomeDeUsuario().trim().toLowerCase(Locale.ROOT);
        }
        return null;
    }

    public Usuario getJogador() {
        if (jogadores.isEmpty()) {
            return null;
        }
        return jogadores.get(0);
    }

    public void setJogador(Usuario jogador) {
        if (jogadores.isEmpty()) {
            jogadores.add(jogador);
        } else {
            jogadores.set(0, jogador);
        }
    }

    public ArrayList<Usuario> getJogadores() {
        return new ArrayList<>(jogadores);
    }

    public void setJogadores(ArrayList<Usuario> jogadores) {
        this.jogadores = new ArrayList<>(jogadores);
    }

    public String getPalavra() {
        return palavra;
    }

    public void setPalavra(String palavra) {
        this.palavra = palavra;
    }

    public ArrayList<String> getPalavrasUtilizadas() {
        if (palavrasUtilizadas == null) {
            palavrasUtilizadas = new ArrayList<>();
        }
        if (palavrasUtilizadas.isEmpty() && palavra != null && !palavra.trim().isEmpty()) {
            palavrasUtilizadas.add(palavra.trim().toUpperCase());
        }
        return palavrasUtilizadas;
    }

    public void adicionarPalavraUtilizada(String palavra) {
        if (palavra != null && !palavra.trim().isEmpty()) {
            String normalizada = palavra.trim().toUpperCase();
            if (!getPalavrasUtilizadas().contains(normalizada)) {
                getPalavrasUtilizadas().add(normalizada);
            }
            if (this.palavra == null || this.palavra.trim().isEmpty()) {
                this.palavra = normalizada;
            }
        }
    }

    public int getNivelDificuldade() {
        return nivelDificuldade;
    }

    public void setNivelDificuldade(int nivelDificuldade) {
        this.nivelDificuldade = nivelDificuldade;
    }

    public String getDescricaoDificuldade() {
        return Vocabulo.descricaoDificuldade(nivelDificuldade);
    }

    public String getDica() {
        return dica;
    }

    public void setDica(String dica) {
        this.dica = dica;
    }

    public ArrayList<Character> getLetrasTentadas() {
        return letrasTentadas;
    }

    public void setLetrasTentadas(ArrayList<Character> letrasTentadas) {
        this.letrasTentadas = letrasTentadas;
    }

    public ArrayList<Palpite> getPalpites() {
        if (palpites == null) {
            palpites = new ArrayList<>();
        }
        return palpites;
    }

    public void adicionarPalpite(Palpite palpite) {
        if (palpite != null) {
            getPalpites().add(palpite);
        }
    }

    public ArrayList<String> getLogs() {
        if (logs == null) {
            logs = new ArrayList<>();
        }
        return logs;
    }

    public void registrarLog(String mensagem) {
        if (mensagem != null && !mensagem.trim().isEmpty()) {
            getLogs().add(mensagem.trim());
        }
    }

    public Map<String, Integer> getPontosPorJogador() {
        if (pontosPorJogador == null) {
            pontosPorJogador = new LinkedHashMap<>();
        }
        return pontosPorJogador;
    }

    public void definirPontosJogador(Usuario usuario, int valor) {
        String chave = chaveUsuario(usuario);
        if (chave != null) {
            getPontosPorJogador().put(chave, valor);
        }
    }

    public int getPontosDoJogador(Usuario usuario) {
        String chave = chaveUsuario(usuario);
        if (chave != null && getPontosPorJogador().containsKey(chave)) {
            return getPontosPorJogador().get(chave);
        }
        if (jogadores.size() == 1 && chave != null && chave.equals(chaveUsuario(jogadores.get(0)))) {
            return pontos;
        }
        return 0;
    }

    public Map<String, Integer> getPontosCompetitivosPorJogador() {
        if (pontosCompetitivosPorJogador == null) {
            pontosCompetitivosPorJogador = new LinkedHashMap<>();
        }
        return pontosCompetitivosPorJogador;
    }

    public void definirPontosCompetitivosJogador(Usuario usuario, int valor) {
        String chave = chaveUsuario(usuario);
        if (chave != null) {
            getPontosCompetitivosPorJogador().put(chave, valor);
        }
    }

    public int getPontosCompetitivosDoJogador(Usuario usuario) {
        String chave = chaveUsuario(usuario);
        if (chave == null) {
            return 0;
        }
        return getPontosCompetitivosPorJogador().getOrDefault(chave, 0);
    }

    public ArrayList<SubPartida> getSubPartidas() {
        if (subPartidas == null) {
            subPartidas = new ArrayList<>();
        }
        return subPartidas;
    }

    public void adicionarSubPartida(SubPartida subPartida) {
        if (subPartida != null) {
            getSubPartidas().add(subPartida);
            adicionarPalavraUtilizada(subPartida.getPalavra());
        }
    }

    public int getErros() {
        return erros;
    }

    public void setErros(int erros) {
        this.erros = erros;
    }

    public int getMaxErros() {
        return maxErros;
    }

    public void setMaxErros(int maxErros) {
        this.maxErros = maxErros;
    }

    public int getPontos() {
        return pontos;
    }

    public void setPontos(int pontos) {
        this.pontos = pontos;
    }

    public boolean isVitoria() {
        return vitoria;
    }

    public void setVitoria(boolean vitoria) {
        this.vitoria = vitoria;
    }

    public boolean isEmpate() {
        return empate;
    }

    public void setEmpate(boolean empate) {
        this.empate = empate;
    }

    public String getVencedorNome() {
        return vencedorNome;
    }

    public void setVencedorNome(String vencedorNome) {
        this.vencedorNome = vencedorNome;
    }

    public boolean isFinalizada() {
        if (TIPO_COMPETITIVA.equalsIgnoreCase(modoDeJogo)) {
            return finalizada;
        }
        return finalizada || vitoria || erros >= maxErros;
    }

    public void setFinalizada(boolean finalizada) {
        this.finalizada = finalizada;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getModoDeJogo() {
        return modoDeJogo;
    }

    public void setModoDeJogo(String modoDeJogo) {
        this.modoDeJogo = modoDeJogo;
    }

    public boolean isCompetitiva() {
        return TIPO_COMPETITIVA.equalsIgnoreCase(modoDeJogo);
    }

    public String getJogadoresFormatado() {
        if (jogadores == null || jogadores.isEmpty()) {
            return "-";
        }
        List<String> nomes = new ArrayList<>();
        for (Usuario u : jogadores) {
            if (u != null && u.getNomeDeUsuario() != null) {
                nomes.add(u.getNomeDeUsuario());
            }
        }
        return nomes.isEmpty() ? "-" : String.join(" x ", nomes);
    }

    public String getPalavrasFormatadas() {
        List<String> lista = getPalavrasUtilizadas();
        return lista.isEmpty() ? "-" : String.join(", ", lista);
    }

    public String getPontuacaoFormatada() {
        if (!isCompetitiva()) {
            return String.valueOf(pontos);
        }
        List<String> partes = new ArrayList<>();
        for (Usuario u : jogadores) {
            if (u != null) {
                partes.add(u.getNomeDeUsuario() + ": " + getPontosDoJogador(u)
                    + " (" + getPontosCompetitivosDoJogador(u) + " pts comp.)");
            }
        }
        return partes.isEmpty() ? String.valueOf(pontos) : String.join(" | ", partes);
    }

    public String getResultado() {
        if (!isFinalizada()) {
            return "Em andamento";
        }

        if (isCompetitiva()) {
            if (empate) {
                return "Empate";
            }
            if (vencedorNome != null && !vencedorNome.trim().isEmpty()) {
                return "Vitória de " + vencedorNome;
            }
            return "Finalizada";
        }

        if (vitoria) {
            return "Vitória";
        }

        return "Derrota";
    }

    public String getObservacao() {
        if (isCompetitiva()) {
            return getSubPartidas().size() + " sub-partidas";
        }
        if (erros == 1) {
            return "1 erro";
        }
        return erros + " erros";
    }
}
