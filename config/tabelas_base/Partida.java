package config.tabelas_base;


import java.time.LocalDateTime;
import java.util.ArrayList;

public class Partida {

    private ArrayList<Usuario> jogadores = new ArrayList<>();
    private String palavra;
    private ArrayList<Character> letrasTentadas = new ArrayList<>();

    private int erros;
    private int maxErros = 6;
    private int pontos;

    private boolean vitoria;
    private boolean finalizada;

    private LocalDateTime dataHora;
    private String modoDeJogo = "Solo";


    public Partida(Usuario jogador, String palavra) {
        jogadores.add(jogador);
        this.palavra = palavra;
        dataHora = LocalDateTime.now();
    }

    public Partida(ArrayList<Usuario> jogadores, String palavra, String modoDeJogo) {
        this.jogadores = new ArrayList<>(jogadores);
        this.palavra = palavra;
        this.modoDeJogo = modoDeJogo;
        dataHora = LocalDateTime.now();
    }

    public Partida() {
        dataHora = LocalDateTime.now();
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

    public ArrayList<Character> getLetrasTentadas() {
        return letrasTentadas;
    }

    public void setLetrasTentadas(ArrayList<Character> letrasTentadas) {
        this.letrasTentadas = letrasTentadas;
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

    public boolean isFinalizada() {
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

    public String getResultado() {
        if (!isFinalizada()) {
            return "Em andamento";
        }

        if (vitoria) {
            return "Vitória";
        }

        return "Derrota";
    }
    public String getObservacao() {
        if (erros == 1) {
            return "1 erro";
        }

        return erros + " erros";
    }

}