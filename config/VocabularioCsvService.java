package config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import config.tabelas_base.Vocabulo;

/**
 * Processa arquivos CSV para atualizar a base de vocábulos da Central.
 * Estrutura esperada por linha:
 * operacao (0=cadastrar, 1=editar, 2=excluir), palavra, nivelDificuldade (0=fácil, 1=médio, 2=difícil), dica
 */
public final class VocabularioCsvService {

    public static final int OP_CADASTRAR = 0;
    public static final int OP_EDITAR = 1;
    public static final int OP_EXCLUIR = 2;

    public static final class LinhaRejeitada {
        private final int numeroLinha;
        private final String conteudoOriginal;
        private final String motivo;

        public LinhaRejeitada(int numeroLinha, String conteudoOriginal, String motivo) {
            this.numeroLinha = numeroLinha;
            this.conteudoOriginal = conteudoOriginal;
            this.motivo = motivo;
        }

        public int getNumeroLinha() {
            return numeroLinha;
        }

        public String getConteudoOriginal() {
            return conteudoOriginal;
        }

        public String getMotivo() {
            return motivo;
        }

        public String formatarLinhaComMotivo() {
            return conteudoOriginal + ", " + motivo;
        }
    }

    public static final class ResultadoImportacao {
        private int totalLinhasProcessadas;
        private int cadastradas;
        private int editadas;
        private int excluidas;
        private final List<LinhaRejeitada> rejeitadas = new ArrayList<>();

        public int getTotalLinhasProcessadas() {
            return totalLinhasProcessadas;
        }

        public int getCadastradas() {
            return cadastradas;
        }

        public int getEditadas() {
            return editadas;
        }

        public int getExcluidas() {
            return excluidas;
        }

        public List<LinhaRejeitada> getRejeitadas() {
            return new ArrayList<>(rejeitadas);
        }

        public int getTotalAceitas() {
            return cadastradas + editadas + excluidas;
        }

        public String gerarRelatorioTexto() {
            StringBuilder sb = new StringBuilder();
            sb.append("Resumo da importação de CSV\n");
            sb.append("Linhas analisadas: ").append(totalLinhasProcessadas).append("\n");
            sb.append("Cadastradas: ").append(cadastradas).append("\n");
            sb.append("Editadas: ").append(editadas).append("\n");
            sb.append("Excluídas: ").append(excluidas).append("\n");
            sb.append("Ignoradas/Rejeitadas: ").append(rejeitadas.size()).append("\n\n");

            if (rejeitadas.isEmpty()) {
                sb.append("Nenhuma linha foi rejeitada.");
            } else {
                sb.append("Linhas rejeitadas (linha original + motivo de não aceitação):\n");
                for (LinhaRejeitada item : rejeitadas) {
                    sb.append("Linha ").append(item.getNumeroLinha()).append(": ")
                      .append(item.formatarLinhaComMotivo()).append("\n");
                }
            }
            return sb.toString();
        }
    }

    private VocabularioCsvService() {}

    public static ResultadoImportacao importar(File arquivoCsv, Central central) throws Exception {
        if (arquivoCsv == null || !arquivoCsv.exists() || !arquivoCsv.isFile()) {
            throw new IllegalArgumentException("Arquivo CSV inválido ou inexistente.");
        }
        if (central == null) {
            throw new IllegalArgumentException("Central não inicializada.");
        }

        ResultadoImportacao resultado = new ResultadoImportacao();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivoCsv), StandardCharsets.UTF_8))) {

            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;

                if (numeroLinha == 1 && linha.startsWith("\uFEFF")) {
                    linha = linha.substring(1);
                }

                if (linha.trim().isEmpty()) {
                    continue;
                }

                resultado.totalLinhasProcessadas++;
                processarLinha(numeroLinha, linha, central, resultado);
            }
        }

        return resultado;
    }

    private static void processarLinha(
        int numeroLinha,
        String linhaOriginal,
        Central central,
        ResultadoImportacao resultado
    ) {
        String[] partes = linhaOriginal.split(",", 4);
        if (partes.length < 4) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: estrutura inválida (esperado: operação, palavra, dificuldade, dica)"
            ));
            return;
        }

        String opStr = partes[0].trim();
        String palavraStr = partes[1].trim();
        String difStr = partes[2].trim();
        String dicaStr = partes[3].trim();

        int operacao;
        try {
            operacao = Integer.parseInt(opStr);
        } catch (NumberFormatException ex) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: operação inválida '" + opStr + "' (use 0=cadastrar, 1=editar, 2=excluir)"
            ));
            return;
        }

        if (operacao < OP_CADASTRAR || operacao > OP_EXCLUIR) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: operação fora do intervalo permitido (use 0, 1 ou 2)"
            ));
            return;
        }

        if (palavraStr.isEmpty() || !palavraStr.matches("^[\\p{L}]+$")) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: palavra inválida (informe apenas letras, sem espaços ou números)"
            ));
            return;
        }

        int dificuldade;
        try {
            dificuldade = Integer.parseInt(difStr);
        } catch (NumberFormatException ex) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: nível de dificuldade inválido '" + difStr + "' (use 0=fácil, 1=médio, 2=difícil)"
            ));
            return;
        }

        if (dificuldade < Vocabulo.FACIL || dificuldade > Vocabulo.DIFICIL) {
            resultado.rejeitadas.add(new LinhaRejeitada(
                numeroLinha,
                linhaOriginal,
                "Motivo: nível de dificuldade fora do intervalo (use 0, 1 ou 2)"
            ));
            return;
        }

        Vocabulo existente = central.buscarVocabulo(palavraStr);

        switch (operacao) {
            case OP_CADASTRAR:
                if (dicaStr.isEmpty()) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: dica obrigatória para cadastrar nova palavra"
                    ));
                    return;
                }
                if (existente != null) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: palavra '" + Vocabulo.normalizarPalavra(palavraStr) + "' já está cadastrada"
                    ));
                    return;
                }
                central.adicionarVocabulo(new Vocabulo(palavraStr, dificuldade, dicaStr));
                resultado.cadastradas++;
                break;

            case OP_EDITAR:
                if (dicaStr.isEmpty()) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: dica obrigatória para editar palavra"
                    ));
                    return;
                }
                if (existente == null) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: palavra '" + Vocabulo.normalizarPalavra(palavraStr) + "' não encontrada para edição"
                    ));
                    return;
                }
                if (existente.getNivelDificuldade() != dificuldade) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: não é possível alterar a dificuldade da palavra (atual: "
                            + existente.getNivelDificuldade() + " - " + existente.getDescricaoDificuldade() + ")"
                    ));
                    return;
                }
                existente.setDica(dicaStr);
                resultado.editadas++;
                break;

            case OP_EXCLUIR:
                if (existente == null) {
                    resultado.rejeitadas.add(new LinhaRejeitada(
                        numeroLinha,
                        linhaOriginal,
                        "Motivo: palavra '" + Vocabulo.normalizarPalavra(palavraStr) + "' não encontrada para exclusão"
                    ));
                    return;
                }
                central.removerVocabulo(palavraStr);
                resultado.excluidas++;
                break;

            default:
                break;
        }
    }
}
