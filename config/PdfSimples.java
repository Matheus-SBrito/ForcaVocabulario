package config;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerador de PDF simples (somente a API nativa do Java, sem bibliotecas externas).
 * Produz documentos A4 com título, tabela de texto e paginação automática.
 * Fontes padrão do PDF (Helvetica) com codificação WinAnsi, que cobre acentos do português.
 */
public final class PdfSimples {

    private static final int LARGURA = 595;
    private static final int ALTURA = 842;
    private static final int MARGEM = 50;
    private static final int ALTURA_LINHA = 18;

    private PdfSimples() {}

    /**
     * @param titulo      título exibido no topo da primeira página
     * @param subtitulo   texto menor abaixo do título (pode ser null)
     * @param cabecalhos  títulos das colunas
     * @param larguras    largura de cada coluna em pontos (mesma quantidade dos cabeçalhos)
     * @param linhas      linhas da tabela
     */
    public static void gerar(File destino, String titulo, String subtitulo,
                             String[] cabecalhos, int[] larguras, List<String[]> linhas) throws IOException {

        List<StringBuilder> paginas = new ArrayList<>();
        StringBuilder atual = novaPagina(paginas);
        int y = ALTURA - MARGEM;

        texto(atual, "F2", 18, MARGEM, y, titulo);
        y -= 22;
        if (subtitulo != null && !subtitulo.isEmpty()) {
            texto(atual, "F1", 10, MARGEM, y, subtitulo);
            y -= 22;
        }
        y -= 6;
        y = cabecalho(atual, cabecalhos, larguras, y);

        for (String[] linha : linhas) {
            if (y < MARGEM + 30) {
                atual = novaPagina(paginas);
                y = ALTURA - MARGEM;
                y = cabecalho(atual, cabecalhos, larguras, y);
            }
            int x = MARGEM;
            for (int i = 0; i < larguras.length; i++) {
                String valor = i < linha.length && linha[i] != null ? linha[i] : "";
                texto(atual, "F1", 10, x + 3, y, cortar(valor, larguras[i]));
                x += larguras[i];
            }
            y -= ALTURA_LINHA;
        }

        if (linhas.isEmpty()) {
            texto(atual, "F1", 10, MARGEM + 3, y, "Nenhum registro encontrado.");
        }

        String geradoEm = "Gerado em "
            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        for (int i = 0; i < paginas.size(); i++) {
            texto(paginas.get(i), "F1", 8, MARGEM, 30,
                geradoEm + "  -  Página " + (i + 1) + " de " + paginas.size());
        }

        escrever(destino, paginas);
    }

    private static StringBuilder novaPagina(List<StringBuilder> paginas) {
        StringBuilder sb = new StringBuilder();
        paginas.add(sb);
        return sb;
    }

    private static int cabecalho(StringBuilder pagina, String[] cabecalhos, int[] larguras, int y) {
        int total = 0;
        int x = MARGEM;
        for (int i = 0; i < cabecalhos.length; i++) {
            texto(pagina, "F2", 10, x + 3, y, cabecalhos[i]);
            x += larguras[i];
            total += larguras[i];
        }
        pagina.append("0.5 w ").append(MARGEM).append(' ').append(y - 5).append(" m ")
              .append(MARGEM + total).append(' ').append(y - 5).append(" l S\n");
        return y - ALTURA_LINHA - 4;
    }

    // Corta o texto de forma aproximada (Helvetica 10pt ~ 5 pontos por caractere).
    private static String cortar(String valor, int largura) {
        int maximo = Math.max(1, (largura - 6) / 5);
        return valor.length() <= maximo ? valor : valor.substring(0, Math.max(1, maximo - 3)) + "...";
    }

    private static void texto(StringBuilder sb, String fonte, int tamanho, int x, int y, String valor) {
        sb.append("BT /").append(fonte).append(' ').append(tamanho).append(" Tf ")
          .append(x).append(' ').append(y).append(" Td (")
          .append(escapar(valor)).append(") Tj ET\n");
    }

    private static String escapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c < 32) {
                sb.append(' ');
            } else if (c > 255) {
                sb.append('?');
            } else if (c > 126) {
                sb.append(String.format("\\%03o", (int) c)); // octal: seguro para bytes Latin-1
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static void escrever(File destino, List<StringBuilder> paginas) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        int totalObjetos = 4 + 2 * paginas.size();

        out.write("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));

        objeto(out, offsets, "<< /Type /Catalog /Pages 2 0 R >>");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < paginas.size(); i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        objeto(out, offsets, "<< /Type /Pages /Kids [" + kids + "] /Count " + paginas.size() + " >>");
        objeto(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        objeto(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        for (int i = 0; i < paginas.size(); i++) {
            int conteudo = 6 + 2 * i;
            objeto(out, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + LARGURA + " " + ALTURA
                + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + conteudo + " 0 R >>");
            byte[] fluxo = paginas.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
            offsets.add(out.size());
            out.write(((offsets.size()) + " 0 obj\n<< /Length " + fluxo.length + " >>\nstream\n")
                .getBytes(StandardCharsets.US_ASCII));
            out.write(fluxo);
            out.write("\nendstream\nendobj\n".getBytes(StandardCharsets.US_ASCII));
        }

        int inicioXref = out.size();
        StringBuilder xref = new StringBuilder("xref\n0 " + (totalObjetos + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) {
            xref.append(String.format("%010d 00000 n \n", offset));
        }
        xref.append("trailer\n<< /Size ").append(totalObjetos + 1).append(" /Root 1 0 R >>\nstartxref\n")
            .append(inicioXref).append("\n%%EOF\n");
        out.write(xref.toString().getBytes(StandardCharsets.US_ASCII));

        try (FileOutputStream fos = new FileOutputStream(destino)) {
            out.writeTo(fos);
        }
    }

    private static void objeto(ByteArrayOutputStream out, List<Integer> offsets, String corpo) throws IOException {
        offsets.add(out.size());
        out.write((offsets.size() + " 0 obj\n" + corpo + "\nendobj\n").getBytes(StandardCharsets.US_ASCII));
    }
}
