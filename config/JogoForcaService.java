package config;

import java.awt.Image;
import java.text.Normalizer;
import java.util.Set;

import javax.swing.ImageIcon;

import config.tabelas_base.Vocabulo;

/**
 * Regras compartilhadas do jogo da forca: cálculo de pontuação,
 * normalização de letras (acentos) e seleção da imagem da forca por erros.
 */
public final class JogoForcaService {

    private static final String[] IMAGENS_FORCA = {
        "/images/forca.png",
        "/images/forcacomcabeca.png",
        "/images/forcatronco.png",
        "/images/forcabraco1.png",
        "/images/forcabraco2.png",
        "/images/forcaperna1.png",
        "/images/forcaBonecoCompleto.png"
    };

    private JogoForcaService() {}

    public static int pontosBasePorComprimento(String palavra) {
        int len = Vocabulo.normalizarPalavra(palavra).length();
        if (len <= 4) {
            return 100;
        }
        if (len <= 6) {
            return 150;
        }
        if (len <= 8) {
            return 200;
        }
        return 300;
    }

    public static double multiplicadorDificuldade(int nivelDificuldade) {
        switch (nivelDificuldade) {
            case Vocabulo.FACIL:
                return 1.0;
            case Vocabulo.MEDIO:
                return 1.5;
            case Vocabulo.DIFICIL:
                return 2.0;
            default:
                return 1.0;
        }
    }

    public static int bonusEficiencia(int erros) {
        if (erros <= 0) {
            return 100;
        }
        if (erros == 1) {
            return 75;
        }
        if (erros == 2) {
            return 50;
        }
        if (erros == 3) {
            return 25;
        }
        if (erros <= 5) {
            return 0;
        }
        return -100;
    }

    public static int calcularPontuacao(String palavra, int nivelDificuldade, int erros, boolean vitoria) {
        if (!vitoria || erros >= 6) {
            return -100;
        }
        int base = pontosBasePorComprimento(palavra);
        double mult = multiplicadorDificuldade(nivelDificuldade);
        return (int) Math.round(base * mult) + bonusEficiencia(erros);
    }

    public static char normalizarLetra(char c) {
        String s = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        if (s.isEmpty()) {
            return Character.toUpperCase(c);
        }
        return Character.toUpperCase(s.charAt(0));
    }

    public static boolean palavraContemLetra(String palavra, char letra) {
        char alvo = normalizarLetra(letra);
        String p = Vocabulo.normalizarPalavra(palavra);
        for (int i = 0; i < p.length(); i++) {
            if (normalizarLetra(p.charAt(i)) == alvo) {
                return true;
            }
        }
        return false;
    }

    public static boolean palavraCompleta(String palavra, Set<Character> letrasCorretas) {
        String p = Vocabulo.normalizarPalavra(palavra);
        if (p.isEmpty()) {
            return false;
        }
        for (int i = 0; i < p.length(); i++) {
            char base = normalizarLetra(p.charAt(i));
            if (Character.isLetter(base) && !letrasCorretas.contains(base)) {
                return false;
            }
        }
        return true;
    }

    public static String mascararPalavra(String palavra, Set<Character> letrasCorretas) {
        String p = Vocabulo.normalizarPalavra(palavra);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length(); i++) {
            char original = p.charAt(i);
            char base = normalizarLetra(original);
            if (i > 0) {
                sb.append(" ");
            }
            if (!Character.isLetter(base) || letrasCorretas.contains(base)) {
                sb.append(original);
            } else {
                sb.append("_");
            }
        }
        return sb.toString();
    }

    public static ImageIcon carregarImagemForca(int erros, int alturaPx) {
        int idx = Math.max(0, Math.min(erros, IMAGENS_FORCA.length - 1));
        String caminho = IMAGENS_FORCA[idx];
        java.net.URL url = JogoForcaService.class.getResource(caminho);
        ImageIcon original = (url != null)
            ? new ImageIcon(url)
            : new ImageIcon("." + caminho);
        Image img = original.getImage().getScaledInstance(-1, alturaPx, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
