package config.tabelas_base;

import java.util.Objects;

public class Vocabulo {

    public static final int FACIL = 0;
    public static final int MEDIO = 1;
    public static final int DIFICIL = 2;

    private String palavra;
    private int nivelDificuldade;
    private String dica;

    public Vocabulo() {}

    public Vocabulo(String palavra, int nivelDificuldade, String dica) {
        this.palavra = normalizarPalavra(palavra);
        this.nivelDificuldade = nivelDificuldade;
        this.dica = dica == null ? "" : dica.trim();
    }

    public static String normalizarPalavra(String palavra) {
        return palavra == null ? "" : palavra.trim().toUpperCase();
    }

    public static String descricaoDificuldade(int nivel) {
        switch (nivel) {
            case FACIL:
                return "Fácil";
            case MEDIO:
                return "Médio";
            case DIFICIL:
                return "Difícil";
            default:
                return "Desconhecida";
        }
    }

    public String getPalavra() {
        return palavra;
    }

    public void setPalavra(String palavra) {
        this.palavra = normalizarPalavra(palavra);
    }

    public int getNivelDificuldade() {
        return nivelDificuldade;
    }

    public void setNivelDificuldade(int nivelDificuldade) {
        this.nivelDificuldade = nivelDificuldade;
    }

    public String getDica() {
        return dica;
    }

    public void setDica(String dica) {
        this.dica = dica == null ? "" : dica.trim();
    }

    public String getDescricaoDificuldade() {
        return descricaoDificuldade(nivelDificuldade);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Vocabulo)) {
            return false;
        }
        Vocabulo outro = (Vocabulo) obj;
        if (palavra == null || outro.palavra == null) {
            return false;
        }
        return palavra.trim().equalsIgnoreCase(outro.palavra.trim());
    }

    @Override
    public int hashCode() {
        return Objects.hash(palavra == null ? "" : palavra.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return palavra + " (" + getDescricaoDificuldade() + ")";
    }
}
