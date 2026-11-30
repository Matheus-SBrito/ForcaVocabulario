package config.tabelas_base;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Aviso {

    public static final String STATUS_ENVIADO = "ENVIADO";
    public static final String STATUS_LIDO = "LIDO";

    private String id;
    private String titulo;
    private String mensagem;
    private LocalDateTime dataEnvio;
    private String destinatarioEmail; // null ou vazio => para todos os jogadores ativos
    private String status = STATUS_ENVIADO;
    private LocalDateTime dataVisualizacao;
    private Map<String, LocalDateTime> leiturasPorJogador = new LinkedHashMap<>();

    public Aviso() {
        this.dataEnvio = LocalDateTime.now();
    }

    public Aviso(String titulo, String mensagem, String destinatarioEmail) {
        this.id = String.valueOf(System.nanoTime());
        this.titulo = titulo == null ? "" : titulo.trim();
        this.mensagem = mensagem == null ? "" : mensagem.trim();
        this.destinatarioEmail = (destinatarioEmail == null || destinatarioEmail.trim().isEmpty())
            ? null
            : destinatarioEmail.trim().toLowerCase(Locale.ROOT);
        this.dataEnvio = LocalDateTime.now();
        this.status = STATUS_ENVIADO;
    }

    private Object readResolve() {
        if (leiturasPorJogador == null) {
            leiturasPorJogador = new LinkedHashMap<>();
        }
        if (status == null || status.trim().isEmpty()) {
            status = STATUS_ENVIADO;
        }
        return this;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(LocalDateTime dataEnvio) {
        this.dataEnvio = dataEnvio;
    }

    public String getDestinatarioEmail() {
        return destinatarioEmail;
    }

    public void setDestinatarioEmail(String destinatarioEmail) {
        this.destinatarioEmail = (destinatarioEmail == null || destinatarioEmail.trim().isEmpty())
            ? null
            : destinatarioEmail.trim().toLowerCase(Locale.ROOT);
    }

    public boolean isParaTodos() {
        return destinatarioEmail == null || destinatarioEmail.trim().isEmpty();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataVisualizacao() {
        return dataVisualizacao;
    }

    public void setDataVisualizacao(LocalDateTime dataVisualizacao) {
        this.dataVisualizacao = dataVisualizacao;
    }

    public Map<String, LocalDateTime> getLeiturasPorJogador() {
        if (leiturasPorJogador == null) {
            leiturasPorJogador = new LinkedHashMap<>();
        }
        return leiturasPorJogador;
    }

    public boolean foiLidoPor(Usuario usuario) {
        String chave = chaveUsuario(usuario);
        if (chave == null) {
            return false;
        }
        return getLeiturasPorJogador().containsKey(chave);
    }

    public LocalDateTime getDataLeituraPor(Usuario usuario) {
        String chave = chaveUsuario(usuario);
        if (chave == null) {
            return null;
        }
        return getLeiturasPorJogador().get(chave);
    }

    public void marcarComoLidoPor(Usuario usuario) {
        String chave = chaveUsuario(usuario);
        if (chave == null) {
            return;
        }
        LocalDateTime agora = LocalDateTime.now();
        getLeiturasPorJogador().putIfAbsent(chave, agora);
        this.status = STATUS_LIDO;
        if (this.dataVisualizacao == null) {
            this.dataVisualizacao = agora;
        }
    }

    public boolean destinaSeA(Usuario usuario) {
        if (usuario == null || !usuario.isAtivo()) {
            return false;
        }
        if (isParaTodos()) {
            return usuario instanceof Jogador;
        }
        String email = usuario.getEmail();
        return email != null && email.trim().equalsIgnoreCase(destinatarioEmail);
    }

    private static String chaveUsuario(Usuario usuario) {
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
}
