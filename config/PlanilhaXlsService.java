package config;

import config.RankingService.LinhaRanking;
import config.tabelas_base.Jogador;
import config.tabelas_base.Usuario;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Exporta a planilha de jogadores (requisito 17) em arquivo .xls, sem bibliotecas externas.
 * O arquivo usa o formato "Excel 2003 XML (SpreadsheetML)", aberto normalmente pelo
 * Excel e pelo LibreOffice.
 */
public final class PlanilhaXlsService {

    private PlanilhaXlsService() {}

    public static int exportarJogadores(Central central, File destino) throws IOException {
        List<LinhaRanking> solo = RankingService.calcularRankingSolo(central);
        List<LinhaRanking> comp = RankingService.calcularRankingCompetitivo(central);

        try (PrintWriter w = new PrintWriter(destino, "UTF-8")) {
            w.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            w.println("<?mso-application progid=\"Excel.Sheet\"?>");
            w.println("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\""
                + " xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">");
            w.println("<Styles><Style ss:ID=\"cab\"><Font ss:Bold=\"1\"/>"
                + "<Interior ss:Color=\"#FFEFAA\" ss:Pattern=\"Solid\"/></Style></Styles>");
            w.println("<Worksheet ss:Name=\"Jogadores\"><Table>");
            w.println("<Column ss:Width=\"140\"/><Column ss:Width=\"200\"/><Column ss:Width=\"70\"/>"
                + "<Column ss:Width=\"90\"/><Column ss:Width=\"110\"/><Column ss:Width=\"90\"/>");

            w.print("<Row>");
            for (String c : new String[]{"Login", "E-mail", "Situação", "Pontos Solo", "Pontos Competitivo", "Total de Pontos"}) {
                w.print("<Cell ss:StyleID=\"cab\"><Data ss:Type=\"String\">" + xml(c) + "</Data></Cell>");
            }
            w.println("</Row>");

            int total = 0;
            for (Usuario u : central.copiaListaDeJogadores()) {
                if (!(u instanceof Jogador)) {
                    continue;
                }
                LinhaRanking s = RankingService.localizarJogador(solo, u);
                LinhaRanking c = RankingService.localizarJogador(comp, u);
                int ps = s == null ? 0 : s.getPontos();
                int pc = c == null ? 0 : c.getPontos();

                w.print("<Row>");
                texto(w, u.getNomeDeUsuario());
                texto(w, u.getEmail());
                texto(w, u.isAtivo() ? "Ativa" : "Inativa");
                numero(w, ps);
                numero(w, pc);
                numero(w, ps + pc);
                w.println("</Row>");
                total++;
            }
            w.println("</Table></Worksheet></Workbook>");
            return total;
        }
    }

    private static void texto(PrintWriter w, String valor) {
        w.print("<Cell><Data ss:Type=\"String\">" + xml(valor == null ? "" : valor) + "</Data></Cell>");
    }

    private static void numero(PrintWriter w, int valor) {
        w.print("<Cell><Data ss:Type=\"Number\">" + valor + "</Data></Cell>");
    }

    private static String xml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
