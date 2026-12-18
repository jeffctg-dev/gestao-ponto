package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

public final class ObservacoesPdf {

    private ObservacoesPdf() {
    }

    public static PdfPTable criar() {

        PdfPTable tabela = TabelaPdf.criar(1f);

        tabela.addCell(
                TabelaPdf.criarCabecalhoSecao("OBSERVAÇÕES")
        );

        for (int i = 0;
             i < LayoutEspelhoPontoPdf.QUANTIDADE_LINHAS_OBSERVACOES;
             i++) {

            PdfPCell celula = new PdfPCell();

            TabelaPdf.configurarBorda(celula);

            celula.setPadding(0f);

            celula.setFixedHeight(
                    EstiloRelatorioPdf.ALTURA_LINHA_OBSERVACAO
            );

            tabela.addCell(celula);
        }

        tabela.setKeepTogether(true);

        tabela.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_SECAO
        );

        return tabela;
    }
}
