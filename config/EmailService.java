package config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Properties;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Serviço responsável pelo envio de e-mails da aplicação.
 * Caso exista um arquivo "config_email.properties" com credenciais SMTP,
 * tenta envio real via SMTP/SSL; caso contrário, registra o envio em log local
 * para permitir o fluxo completo de recuperação de senha offline.
 */
public final class EmailService {

    private static final String ARQUIVO_CONFIG = "config_email.properties";
    private static final String ARQUIVO_LOG = "emails_enviados.log";

    public static final class ResultadoEnvio {
        private final boolean enviadoViaSmtp;
        private final String detalhe;

        public ResultadoEnvio(boolean enviadoViaSmtp, String detalhe) {
            this.enviadoViaSmtp = enviadoViaSmtp;
            this.detalhe = detalhe;
        }

        public boolean isEnviadoViaSmtp() {
            return enviadoViaSmtp;
        }

        public String getDetalhe() {
            return detalhe;
        }
    }

    private EmailService() {}

    public static ResultadoEnvio enviarEmail(String destinatario, String texto) {
        return enviarEmail(destinatario, "Jogo da Forca - Recuperação de Senha", texto);
    }

    public static ResultadoEnvio enviarEmail(String destinatario, String assunto, String texto) {
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("Destinatário inválido.");
        }

        String destino = destinatario.trim();
        String titulo = (assunto == null || assunto.trim().isEmpty()) ? "Notificação" : assunto.trim();
        String corpo = texto == null ? "" : texto;

        registrarEmLogLocal(destino, titulo, corpo);

        File config = new File(ARQUIVO_CONFIG);
        if (config.exists()) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(config)) {
                props.load(fis);
                String host = props.getProperty("smtp.host", "").trim();
                String portStr = props.getProperty("smtp.port", "465").trim();
                String user = props.getProperty("smtp.user", "").trim();
                String password = props.getProperty("smtp.password", "").trim();
                if (!host.isEmpty() && !user.isEmpty() && !password.isEmpty()) {
                    int port = Integer.parseInt(portStr);
                    enviarViaSmtpSsl(host, port, user, password, destino, titulo, corpo);
                    return new ResultadoEnvio(true, "E-mail enviado via SMTP para " + destino + ".");
                }
            } catch (Exception ex) {
                return new ResultadoEnvio(
                    false,
                    "Falha no SMTP configurado (" + ex.getMessage() + "). Registro salvo em " + ARQUIVO_LOG + "."
                );
            }
        }

        return new ResultadoEnvio(
            false,
            "Envio simulado localmente (sem SMTP configurado). Registro salvo em " + ARQUIVO_LOG + "."
        );
    }

    private static void registrarEmLogLocal(String destinatario, String assunto, String corpo) {
        try (PrintWriter out = new PrintWriter(new FileWriter(ARQUIVO_LOG, StandardCharsets.UTF_8, true))) {
            String agora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            out.println("[" + agora + "] Para: " + destinatario + " | Assunto: " + assunto);
            out.println(corpo);
            out.println("------------------------------------------------------------");
        } catch (Exception ignored) {
        }
    }

    private static void enviarViaSmtpSsl(
        String host,
        int port,
        String user,
        String password,
        String destinatario,
        String assunto,
        String corpo
    ) throws Exception {
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        try (Socket socket = factory.createSocket(host, port)) {
            SSLSocket ssl = (SSLSocket) socket;
            ssl.setSoTimeout(10000);
            BufferedReader in = new BufferedReader(new InputStreamReader(ssl.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(ssl.getOutputStream(), StandardCharsets.UTF_8));

            lerResposta(in, 220);
            enviarComando(out, in, "EHLO localhost", 250);
            enviarComando(out, in, "AUTH LOGIN", 334);
            enviarComando(out, in, Base64.getEncoder().encodeToString(user.getBytes(StandardCharsets.UTF_8)), 334);
            enviarComando(out, in, Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8)), 235);
            enviarComando(out, in, "MAIL FROM:<" + user + ">", 250);
            enviarComando(out, in, "RCPT TO:<" + destinatario + ">", 250);
            enviarComando(out, in, "DATA", 354);

            out.write("From: " + user + "\r\n");
            out.write("To: " + destinatario + "\r\n");
            out.write("Subject: " + assunto + "\r\n");
            out.write("Content-Type: text/plain; charset=UTF-8\r\n\r\n");
            out.write(corpo + "\r\n.\r\n");
            out.flush();
            lerResposta(in, 250);

            enviarComando(out, in, "QUIT", 221);
        }
    }

    private static void enviarComando(BufferedWriter out, BufferedReader in, String cmd, int codigoEsperado) throws Exception {
        out.write(cmd + "\r\n");
        out.flush();
        lerResposta(in, codigoEsperado);
    }

    private static void lerResposta(BufferedReader in, int codigoEsperado) throws Exception {
        String linha;
        while ((linha = in.readLine()) != null) {
            if (linha.length() >= 4 && linha.charAt(3) == ' ') {
                int codigo = Integer.parseInt(linha.substring(0, 3));
                if (codigo != codigoEsperado) {
                    throw new IllegalStateException("SMTP retornou erro: " + linha);
                }
                return;
            }
        }
        throw new IllegalStateException("Conexão SMTP encerrada inesperadamente.");
    }
}
