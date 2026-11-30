package config;

import config.tabelas_base.Partida;
import config.tabelas_base.Partida.SubPartida;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Relatório de palavras mais acertadas e mais erradas (requisito 16).
 * Usa apenas partidas finalizadas do histórico. Em partidas solo conta a palavra da partida;
 * em partidas competitivas conta cada uma das palavras (sub-partidas) do confronto.
 */
public final class RelatorioPalavrasService {

    public static final class LinhaPalavra {
        private final String palavra;
        private int acertos;
        private int erros;

        LinhaPalavra(String palavra) {
            this.palavra = palavra;
        }

        public String getPalavra() { return palavra; }
        public int getAcertos() { return acertos; }
        public int getErros() { return erros; }
        public int getTotal() { return acertos + erros; }
    }

    private RelatorioPalavrasService() {}

    public static List<LinhaPalavra> calcular(Central central) {
        Map<String, LinhaPalavra> mapa = new LinkedHashMap<>();

        for (Partida partida : central.copiaListaDePartidas()) {
            if (partida == null || !partida.isFinalizada()) {
                continue;
            }
            if (partida.isCompetitiva() && !partida.getSubPartidas().isEmpty()) {
                for (SubPartida sub : partida.getSubPartidas()) {
                    registrar(mapa, sub.getPalavra(), sub.isVitoria());
                }
            } else {
                registrar(mapa, partida.getPalavra(), partida.isVitoria());
            }
        }
        return new ArrayList<>(mapa.values());
    }

    public static List<LinhaPalavra> maisAcertadas(List<LinhaPalavra> todas) {
        List<LinhaPalavra> lista = new ArrayList<>();
        for (LinhaPalavra l : todas) {
            if (l.acertos > 0) {
                lista.add(l);
            }
        }
        lista.sort(Comparator.comparingInt(LinhaPalavra::getAcertos).reversed()
            .thenComparing(LinhaPalavra::getPalavra));
        return lista;
    }

    public static List<LinhaPalavra> maisErradas(List<LinhaPalavra> todas) {
        List<LinhaPalavra> lista = new ArrayList<>();
        for (LinhaPalavra l : todas) {
            if (l.erros > 0) {
                lista.add(l);
            }
        }
        lista.sort(Comparator.comparingInt(LinhaPalavra::getErros).reversed()
            .thenComparing(LinhaPalavra::getPalavra));
        return lista;
    }

    private static void registrar(Map<String, LinhaPalavra> mapa, String palavra, boolean acertou) {
        if (palavra == null || palavra.trim().isEmpty()) {
            return;
        }
        String chave = palavra.trim().toUpperCase();
        LinhaPalavra linha = mapa.computeIfAbsent(chave, LinhaPalavra::new);
        if (acertou) {
            linha.acertos++;
        } else {
            linha.erros++;
        }
    }
}
