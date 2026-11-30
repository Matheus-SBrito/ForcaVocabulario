package config;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import config.tabelas_base.Aviso;
import config.tabelas_base.Usuario;
import config.tabelas_base.Partida;
import config.tabelas_base.Vocabulo;

public class Central {

    private static final SecureRandom RANDOM = new SecureRandom();

    private transient Usuario usuarioLogado;

    private ArrayList<Usuario> jogadores =
        new ArrayList<Usuario>();

    private ArrayList<Partida> partidas =
        new ArrayList<Partida>();

    private ArrayList<Vocabulo> vocabulos =
        new ArrayList<Vocabulo>();

    private ArrayList<Aviso> avisos =
        new ArrayList<Aviso>();

    private Map<String, ArrayList<String>> palavrasVistasPorJogador =
        new LinkedHashMap<String, ArrayList<String>>();

    private static Central INSTANCIA;

    private Central() {}

    private Object readResolve() {
        if (jogadores == null) {
            jogadores = new ArrayList<Usuario>();
        }
        if (partidas == null) {
            partidas = new ArrayList<Partida>();
        }
        if (vocabulos == null) {
            vocabulos = new ArrayList<Vocabulo>();
        }
        if (avisos == null) {
            avisos = new ArrayList<Aviso>();
        }
        if (palavrasVistasPorJogador == null) {
            palavrasVistasPorJogador = new LinkedHashMap<String, ArrayList<String>>();
        }
        return this;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void setUsuarioLogado(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
    }

    public ArrayList<Usuario> getJogadores() {
        return jogadores;
    }

    public void setJogadores(ArrayList<Usuario> jogadores) {
        this.jogadores = jogadores;
    }

    public ArrayList<Partida> getPartidas() {
        return partidas;
    }

    public void setPartidas(ArrayList<Partida> partidas) {
        this.partidas = partidas;
    }

    public ArrayList<Vocabulo> getVocabulos() {
        if (vocabulos == null) {
            vocabulos = new ArrayList<Vocabulo>();
        }
        return vocabulos;
    }

    public void setVocabulos(ArrayList<Vocabulo> vocabulos) {
        this.vocabulos = (vocabulos == null) ? new ArrayList<Vocabulo>() : vocabulos;
    }

    public ArrayList<Vocabulo> copiaListaDeVocabulos() {
        return new ArrayList<Vocabulo>(getVocabulos());
    }

    public Vocabulo buscarVocabulo(String palavra) {
        String alvo = Vocabulo.normalizarPalavra(palavra);
        if (alvo.isEmpty()) {
            return null;
        }
        for (Vocabulo v : getVocabulos()) {
            if (v != null && alvo.equalsIgnoreCase(Vocabulo.normalizarPalavra(v.getPalavra()))) {
                return v;
            }
        }
        return null;
    }

    public boolean adicionarVocabulo(Vocabulo vocabulo) {
        if (vocabulo == null || vocabulo.getPalavra() == null || vocabulo.getPalavra().trim().isEmpty()) {
            return false;
        }
        if (buscarVocabulo(vocabulo.getPalavra()) != null) {
            return false;
        }
        getVocabulos().add(vocabulo);
        return true;
    }

    public boolean removerVocabulo(String palavra) {
        Vocabulo encontrado = buscarVocabulo(palavra);
        if (encontrado == null) {
            return false;
        }
        return getVocabulos().remove(encontrado);
    }

    public boolean temUsuariosCadastrados() {
        return jogadores != null && !jogadores.isEmpty();
    }

    public ArrayList<Aviso> getAvisos() {
        if (avisos == null) {
            avisos = new ArrayList<Aviso>();
        }
        return avisos;
    }

    public ArrayList<Aviso> copiaListaDeAvisos() {
        return new ArrayList<Aviso>(getAvisos());
    }

    public void adicionarAviso(Aviso aviso) {
        if (aviso != null) {
            getAvisos().add(aviso);
        }
    }

    public Map<String, ArrayList<String>> getPalavrasVistasPorJogador() {
        if (palavrasVistasPorJogador == null) {
            palavrasVistasPorJogador = new LinkedHashMap<String, ArrayList<String>>();
        }
        return palavrasVistasPorJogador;
    }

    private String chavePalavrasJogador(Usuario usuario) {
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

    public boolean jaViuPalavra(Usuario usuario, String palavra) {
        String chave = chavePalavrasJogador(usuario);
        String normalizada = Vocabulo.normalizarPalavra(palavra);
        if (chave == null || normalizada.isEmpty()) {
            return false;
        }
        List<String> vistas = getPalavrasVistasPorJogador().get(chave);
        return vistas != null && vistas.contains(normalizada);
    }

    public void registrarPalavraVista(Usuario usuario, String palavra) {
        String chave = chavePalavrasJogador(usuario);
        String normalizada = Vocabulo.normalizarPalavra(palavra);
        if (chave == null || normalizada.isEmpty()) {
            return;
        }
        ArrayList<String> vistas = getPalavrasVistasPorJogador()
            .computeIfAbsent(chave, k -> new ArrayList<String>());
        if (!vistas.contains(normalizada)) {
            vistas.add(normalizada);
        }
    }

    public Vocabulo sortearVocabuloSolo(int nivelDificuldade, Usuario jogador) {
        List<Vocabulo> candidatas = new ArrayList<Vocabulo>();
        for (Vocabulo v : getVocabulos()) {
            if (v == null || v.getNivelDificuldade() != nivelDificuldade) {
                continue;
            }
            if (!jaViuPalavra(jogador, v.getPalavra())) {
                candidatas.add(v);
            }
        }
        if (candidatas.isEmpty()) {
            return null;
        }
        return candidatas.get(RANDOM.nextInt(candidatas.size()));
    }

    public List<Vocabulo> sortearVocabulosCompetitivo(int nivelDificuldade, Usuario jogador1, Usuario jogador2) {
        Map<Integer, List<Vocabulo>> porTamanho = new LinkedHashMap<Integer, List<Vocabulo>>();

        for (Vocabulo v : getVocabulos()) {
            if (v == null || v.getNivelDificuldade() != nivelDificuldade) {
                continue;
            }
            if (jaViuPalavra(jogador1, v.getPalavra()) || jaViuPalavra(jogador2, v.getPalavra())) {
                continue;
            }
            int tamanho = Vocabulo.normalizarPalavra(v.getPalavra()).length();
            if (tamanho <= 0) {
                continue;
            }
            porTamanho.computeIfAbsent(tamanho, k -> new ArrayList<Vocabulo>()).add(v);
        }

        List<List<Vocabulo>> gruposValidos = new ArrayList<List<Vocabulo>>();
        for (List<Vocabulo> grupo : porTamanho.values()) {
            if (grupo.size() >= 2) {
                gruposValidos.add(grupo);
            }
        }

        if (gruposValidos.isEmpty()) {
            return null;
        }

        List<Vocabulo> grupoEscolhido = gruposValidos.get(RANDOM.nextInt(gruposValidos.size()));
        int idx1 = RANDOM.nextInt(grupoEscolhido.size());
        Vocabulo p1 = grupoEscolhido.get(idx1);

        List<Vocabulo> restantes = new ArrayList<Vocabulo>(grupoEscolhido);
        restantes.remove(idx1);
        Vocabulo p2 = restantes.get(RANDOM.nextInt(restantes.size()));

        List<Vocabulo> par = new ArrayList<Vocabulo>(2);
        par.add(p1);
        par.add(p2);
        return par;
    }

    public static Central getINSTANCIA() {
        return INSTANCIA;
    }

    public static void setINSTANCIA(Central iNSTANCIA) {
        INSTANCIA = iNSTANCIA;
    }

    public ArrayList<Partida> copiaListaDePartidas() {
        return new ArrayList<Partida>(partidas);
    }

    public void registrarPartida(Partida partida) {
        if (partida != null) {
            partidas.add(partida);
        }
    }

    // Usado pela persistência para colocar em uso
    // a Central carregada do arquivo
    public static void definirInstancia(Central central) {
        if (central != null) {
            INSTANCIA = central;
        }
    }

    public static Central obterInstancia() {

        if (INSTANCIA == null) {
            INSTANCIA = new Central();
        }

        return INSTANCIA;
    }

    /*
     * ----------------------------
     * Manipulação Básica dos Dados
     * Sem persistência
     * ----------------------------
     */

    // Funções auxiliares

    private boolean usuarioJaCadastrado(Usuario obj) {
        int indice_instancia = jogadores.indexOf(obj);

        return indice_instancia >= 0;
    }

    // Consultar

    public ArrayList<Usuario> copiaListaDeJogadores() {
        return new ArrayList<Usuario>(jogadores);
    }

    public Usuario recuperarJogador(String username) {

        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String identificador = username.trim();

        if (identificador.contains("@")) {
            return recuperarJogadorPorEmail(identificador);
        }

        return recuperarJogadorPorNome(identificador);
    }

    public Usuario recuperarJogadorPorNome(String nomeDeUsuario) {

        if (nomeDeUsuario == null || nomeDeUsuario.trim().isEmpty()) {
            return null;
        }

        // Prefere a conta ativa: o login de uma conta inativada pode ser
        // reutilizado em um novo cadastro (requisito 12).
        String procurado = nomeDeUsuario.trim();
        Usuario contaInativa = null;

        for (Usuario atual : jogadores) {
            if (atual == null || atual.getNomeDeUsuario() == null
                    || !procurado.equalsIgnoreCase(atual.getNomeDeUsuario().trim())) {
                continue;
            }
            if (atual.isAtivo()) {
                return atual;
            }
            if (contaInativa == null) {
                contaInativa = atual;
            }
        }

        return contaInativa;
    }

    // Um login está disponível quando nenhuma conta ATIVA o utiliza.
    public boolean loginDisponivel(String nomeDeUsuario) {
        if (nomeDeUsuario == null || nomeDeUsuario.trim().isEmpty()) {
            return false;
        }
        String procurado = nomeDeUsuario.trim();
        for (Usuario atual : jogadores) {
            if (atual != null && atual.isAtivo() && atual.getNomeDeUsuario() != null
                    && procurado.equalsIgnoreCase(atual.getNomeDeUsuario().trim())) {
                return false;
            }
        }
        return true;
    }

    public Usuario recuperarJogadorPorEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        SearchUsuarioUnique pesquisa = new SearchUsuarioUnique(
            Map.of("email", email)
        );

        if (usuarioJaCadastrado(pesquisa)) {
            return jogadores.get(
                jogadores.indexOf(pesquisa)
            );
        }

        return null;
    }

    // Registrar

    public void registrarJogador(Usuario obj) {

        if (obj == null
                || obj.getNomeDeUsuario() == null
                || obj.getNomeDeUsuario().trim().isEmpty()
                || obj.getEmail() == null
                || obj.getEmail().trim().isEmpty()) {
            return;
        }

        // E-mail é sempre único; o login só conflita com contas ativas.
        for (Usuario atual : jogadores) {
            if (atual == null) {
                continue;
            }
            boolean mesmoEmail = atual.getEmail() != null
                && atual.getEmail().trim().equalsIgnoreCase(obj.getEmail().trim());
            boolean mesmoLogin = atual.isAtivo() && atual.getNomeDeUsuario() != null
                && atual.getNomeDeUsuario().trim().equalsIgnoreCase(obj.getNomeDeUsuario().trim());
            if (mesmoEmail || mesmoLogin) {
                return;
            }
        }
        jogadores.add(obj);
    }

    // Update

    public void updateJogador(Usuario obj) throws Exception {

        if (obj == null
                || obj.getEmail() == null
                || obj.getEmail().trim().isEmpty()
                || obj.getNomeDeUsuario() == null
                || obj.getNomeDeUsuario().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Dados do usuário inválidos."
            );
        }

        int posicaoRegistro = -1;

        for (int i = 0; i < jogadores.size(); i++) {

            Usuario atual = jogadores.get(i);

            if (atual != null
                    && obj.getEmail().equalsIgnoreCase(atual.getEmail())) {

                posicaoRegistro = i;
                break;
            }
        }

        if (posicaoRegistro < 0) {
            throw new Exception("Usuário não encontrado.");
        }

        for (int i = 0; i < jogadores.size(); i++) {

            if (i == posicaoRegistro) {
                continue;
            }

            Usuario outro = jogadores.get(i);

            if (outro != null && outro.isAtivo()
                    && obj.getNomeDeUsuario().equalsIgnoreCase(
                        outro.getNomeDeUsuario()
                    )) {

                throw new Exception(
                    "Já existe outro usuário com esse nome."
                );
            }
        }

        jogadores.set(posicaoRegistro, obj);
    }

    /*
     * ------------------------------------
     * Classe para pesquisa de um usuário
     * Através do email ou do nomeDeUsuario
     * ------------------------------------
     */

    public class SearchUsuarioUnique extends Usuario {

        public SearchUsuarioUnique(Map<String, String> kwargs) {

            setEmail(kwargs.getOrDefault("email", ""));

            setNomeDeUsuario(
                kwargs.getOrDefault("nomeDeUsuario", "")
            );
        }
    }
}