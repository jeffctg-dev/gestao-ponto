package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

public final class TabelaPdf {

    private TabelaPdf() {
    }

    public static PdfPTable criar(float... largurasColunas) {

        PdfPTable tabela = new PdfPTable(largurasColunas.length);

        try {
            tabela.setWidths(largurasColunas);
        } catch (DocumentException e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar as larguras das colunas.",
                    e
            );
        }

        tabela.setWidthPercentage(100);

        return tabela;
    }

    public static PdfPCell criarCelula(String texto) {

        PdfPCell celula = new PdfPCell(
                new Phrase(texto, EstiloRelatorioPdf.fonteConteudo())
        );

        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setPadding(EstiloRelatorioPdf.PADDING_CELULA);
        celula.setBorderWidth(EstiloRelatorioPdf.ESPESSURA_BORDA);

        return celula;
    }

    public static PdfPCell criarCabecalho(String texto) {

        PdfPCell celula = new PdfPCell(
                new Phrase(texto, EstiloRelatorioPdf.fonteCabecalho())
        );

        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setPadding(EstiloRelatorioPdf.PADDING_CABECALHO);
        celula.setBorderWidth(EstiloRelatorioPdf.ESPESSURA_BORDA);

        return celula;
    }

    public static PdfPCell criarCelulaSemBorda(Paragraph paragrafo) {

        PdfPCell celula = new PdfPCell(paragrafo);

        celula.setBorder(PdfPCell.NO_BORDER);
        celula.setPadding(2f);

        return celula;
    }
}