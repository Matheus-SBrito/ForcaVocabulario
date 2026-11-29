package config;

import java.util.ArrayList;
import java.util.Map;

import config.tabelas_base.Usuario;
import config.tabelas_base.Partida;

public class Central {

    private transient Usuario usuarioLogado;

    private ArrayList<Usuario> jogadores =
        new ArrayList<Usuario>();

    private ArrayList<Partida> partidas =
        new ArrayList<Partida>();

    private static Central INSTANCIA;

    private Central() {}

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

        SearchUsuarioUnique pesquisa = new SearchUsuarioUnique(
            Map.of("nomeDeUsuario", nomeDeUsuario)
        );

        if (usuarioJaCadastrado(pesquisa)) {
            return jogadores.get(
                jogadores.indexOf(pesquisa)
            );
        }

        return null;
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

        if (!usuarioJaCadastrado(obj)) {
            jogadores.add(obj);
        }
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

            if (outro != null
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