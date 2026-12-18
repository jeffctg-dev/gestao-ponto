
package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public final class IdentificacaoFuncionarioPdf {

    private IdentificacaoFuncionarioPdf() {
    }

    public static PdfPTable criar(
            String nome,
            String nomeSocial,
            String matricula,
            String cargo,
            String funcao,
            String dataEntrada,
            String dataSaida,
            String tipoEscala,
            List<String> jornada
    ) {

        PdfPTable tabela = TabelaPdf.criar(
                LayoutEspelhoPontoPdf.largurasIdentificacao()
        );

        tabela.addCell(
                TabelaPdf.criarCabecalhoSecao(
                        "DADOS DO FUNCIONÁRIO"
                )
        );

        tabela.addCell(
                TabelaPdf.criarCabecalhoSecao(
                        "JORNADA DE TRABALHO"
                )
        );

        tabela.addCell(
                criarBlocoIdentificacao(
                        nome,
                        nomeSocial,
                        matricula,
                        cargo,
                        funcao,
                        dataEntrada,
                        dataSaida
                )
        );

        tabela.addCell(
                criarBlocoJornada(tipoEscala, jornada)
        );

        tabela.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_SECAO
        );

        return tabela;
    }

    private static PdfPCell criarBlocoIdentificacao(
            String nome,
            String nomeSocial,
            String matricula,
            String cargo,
            String funcao,
            String dataEntrada,
            String dataSaida
    ) {

        PdfPCell celula = TabelaPdf.criarBloco();

        celula.setPadding(
                EstiloRelatorioPdf.PADDING_IDENTIFICACAO
        );

        String nomeExibicao =
                nomeSocial != null && !nomeSocial.isBlank()
                        ? nomeSocial
                        : nome;

        adicionarLinha(celula, "Nome", nomeExibicao);
        adicionarLinha(celula, "Matrícula", matricula);
        adicionarLinha(celula, "Cargo", cargo);
        adicionarLinha(celula, "Função", funcao);
        adicionarLinha(celula, "Entrada", dataEntrada);
        adicionarLinha(celula, "Saída", dataSaida);

        return celula;
    }

    private static PdfPCell criarBlocoJornada(
            String tipoEscala,
            List<String> jornada
    ) {

        PdfPCell celula = TabelaPdf.criarBloco();

        celula.setPadding(
                EstiloRelatorioPdf.PADDING_IDENTIFICACAO
        );

        celula.addElement(
                JornadaTrabalhoPdf.criar(tipoEscala, jornada)
        );

        return celula;
    }

    private static void adicionarLinha(
            PdfPCell celula,
            String rotulo,
            String valor
    ) {

        Paragraph paragrafo = TextoPdf.criarComRotulo(
                rotulo,
                valorOuTraco(valor)
        );

        paragrafo.setLeading(
                EstiloRelatorioPdf.ALTURA_LINHA_IDENTIFICACAO
        );

        celula.addElement(paragrafo);
    }

    private static String valorOuTraco(String valor) {

        return valor == null || valor.isBlank()
                ? "—"
                : valor;
    }
}