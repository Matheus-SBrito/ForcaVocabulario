package config;

import config.tabelas_base.Jogador;
import config.tabelas_base.Partida;
import config.tabelas_base.Usuario;

import java.util.*;

public final class RankingService {

    public static final class LinhaRanking {

        private final String identificador;
        private final String nome;
        private final int pontos;
        private final int posicao;
        private final boolean ativo;

        LinhaRanking(
            String identificador,
            String nome,
            int pontos,
            int posicao,
            boolean ativo
        ) {
            this.identificador = identificador;
            this.nome = nome;
            this.pontos = pontos;
            this.posicao = posicao;
            this.ativo = ativo;
        }

        public String getIdentificador() {
            return identificador;
        }

        public String getNome() {
            return nome;
        }

        public int getPontos() {
            return pontos;
        }

        public int getPosicao() {
            return posicao;
        }

        public boolean isAtivo() {
            return ativo;
        }
    }

    private static final class Acumulado {
        String nome;
        int pontos;
        boolean ativo = true;
    }

    private RankingService() {}

    public static String chave(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        String email = usuario.getEmail();
        if (email != null && !email.trim().isEmpty()) {
            return email.trim().toLowerCase(Locale.ROOT);
        }

        String nome = usuario.getNomeDeUsuario();
        if (nome == null || nome.trim().isEmpty()) {
            return null;
        }

        return nome.trim().toLowerCase(Locale.ROOT);
    }

    public static List<LinhaRanking> calcular(Central central) {
        return calcularRankingSolo(central);
    }

    public static List<LinhaRanking> calcularRankingSolo(Central central) {
        Map<String, Acumulado> mapa = inicializarMapaJogadores(central);

        if (central != null) {
            for (Partida partida : central.copiaListaDePartidas()) {
                if (partida == null || !partida.isFinalizada() || partida.isCompetitiva()) {
                    continue;
                }

                Usuario jogador = partida.getJogador();
                String id = chave(jogador);
                if (id == null) {
                    continue;
                }

                Acumulado acumulado = obterOuCriarAcumulado(mapa, id, jogador);
                int pontosObtidos = partida.getPontosDoJogador(jogador);
                if (pontosObtidos > 0) {
                    acumulado.pontos += pontosObtidos;
                }
            }
        }

        return ordenarERanquear(mapa);
    }

    public static List<LinhaRanking> calcularRankingCompetitivo(Central central) {
        Map<String, Acumulado> mapa = inicializarMapaJogadores(central);

        if (central != null) {
            for (Partida partida : central.copiaListaDePartidas()) {
                if (partida == null || !partida.isFinalizada() || !partida.isCompetitiva()) {
                    continue;
                }

                for (Usuario participante : partida.getJogadores()) {
                    String id = chave(participante);
                    if (id == null) {
                        continue;
                    }

                    Acumulado acumulado = obterOuCriarAcumulado(mapa, id, participante);
                    int ptsComp = partida.getPontosCompetitivosDoJogador(participante);
                    if (ptsComp > 0) {
                        acumulado.pontos += ptsComp;
                    }
                }
            }
        }

        return ordenarERanquear(mapa);
    }

    private static Map<String, Acumulado> inicializarMapaJogadores(Central central) {
        Map<String, Acumulado> mapa = new LinkedHashMap<>();
        if (central == null) {
            return mapa;
        }

        for (Usuario u : central.copiaListaDeJogadores()) {
            if (!(u instanceof Jogador)) {
                continue;
            }
            String id = chave(u);
            if (id == null) {
                continue;
            }
            Acumulado acc = new Acumulado();
            acc.nome = u.getNomeDeUsuario();
            acc.ativo = u.isAtivo();
            acc.pontos = 0;
            mapa.put(id, acc);
        }

        return mapa;
    }

    private static Acumulado obterOuCriarAcumulado(
        Map<String, Acumulado> mapa,
        String id,
        Usuario usuario
    ) {
        Acumulado acumulado = mapa.get(id);
        if (acumulado == null) {
            acumulado = new Acumulado();
            acumulado.ativo = usuario.isAtivo();
            mapa.put(id, acumulado);
        }
        if (usuario.getNomeDeUsuario() != null && !usuario.getNomeDeUsuario().trim().isEmpty()) {
            acumulado.nome = usuario.getNomeDeUsuario();
        }
        acumulado.ativo = usuario.isAtivo();
        return acumulado;
    }

    private static List<LinhaRanking> ordenarERanquear(Map<String, Acumulado> mapa) {
        List<Map.Entry<String, Acumulado>> ordenados = new ArrayList<>(mapa.entrySet());

        ordenados.sort((a, b) -> {
            int porPontos = Integer.compare(b.getValue().pontos, a.getValue().pontos);
            if (porPontos != 0) {
                return porPontos;
            }
            String nomeA = a.getValue().nome == null ? "" : a.getValue().nome;
            String nomeB = b.getValue().nome == null ? "" : b.getValue().nome;
            return nomeA.compareToIgnoreCase(nomeB);
        });

        List<LinhaRanking> resultado = new ArrayList<>();
        for (int i = 0; i < ordenados.size(); i++) {
            Map.Entry<String, Acumulado> entrada = ordenados.get(i);
            resultado.add(new LinhaRanking(
                entrada.getKey(),
                entrada.getValue().nome,
                entrada.getValue().pontos,
                i + 1,
                entrada.getValue().ativo
            ));
        }
        return resultado;
    }

    public static LinhaRanking localizarJogador(
        List<LinhaRanking> ranking,
        Usuario usuario
    ) {
        String id = chave(usuario);
        if (id == null || ranking == null) {
            return null;
        }

        for (LinhaRanking linha : ranking) {
            if (id.equals(linha.getIdentificador())) {
                return linha;
            }
        }
        return null;
    }
}
