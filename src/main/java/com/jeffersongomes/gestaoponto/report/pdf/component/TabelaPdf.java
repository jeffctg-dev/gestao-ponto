package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.awt.Color;

public final class TabelaPdf {

    private TabelaPdf() {
    }

    public static PdfPTable criar(float... largurasColunas) {

        PdfPTable tabela =
                new PdfPTable(largurasColunas.length);

        try {
            tabela.setWidths(largurasColunas);
        } catch (DocumentException e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar a tabela.", e
            );
        }

        tabela.setWidthPercentage(100f);

        return tabela;
    }

    public static PdfPCell criarCelula(String texto) {
        return criarCelula(
                texto,
                EstiloRelatorioPdf.COR_FUNDO
        );
    }

    public static PdfPCell criarCelula(
            String texto,
            Color fundo
    ) {
        return criarCelulaBase(
                texto,
                EstiloRelatorioPdf.fonteTabela(),
                fundo,
                EstiloRelatorioPdf.PADDING_CELULA,
                EstiloRelatorioPdf.ALTURA_LINHA_TABELA
        );
    }

    public static PdfPCell criarCabecalho(String texto) {

        return criarCelulaBase(
                texto,
                EstiloRelatorioPdf.fonteCabecalho(),
                EstiloRelatorioPdf.COR_CABECALHO,
                EstiloRelatorioPdf.PADDING_CABECALHO,
                EstiloRelatorioPdf.ALTURA_LINHA_CABECALHO
        );
    }

    public static PdfPCell criarCabecalhoSecao(String texto) {

        PdfPCell celula = criarCelulaBase(
                texto,
                EstiloRelatorioPdf.fonteSecao(),
                EstiloRelatorioPdf.COR_CABECALHO,
                EstiloRelatorioPdf.PADDING_SECAO,
                EstiloRelatorioPdf.ALTURA_CABECALHO_SECAO
        );

        celula.setHorizontalAlignment(Element.ALIGN_LEFT);

        return celula;
    }

    public static PdfPCell criarTotalizador(String texto) {

        return criarCelulaBase(
                texto,
                EstiloRelatorioPdf.fonteTotalizador(),
                EstiloRelatorioPdf.COR_TOTALIZADOR,
                EstiloRelatorioPdf.PADDING_CELULA,
                EstiloRelatorioPdf.ALTURA_LINHA_TOTALIZADOR
        );
    }

    public static PdfPCell criarCelulaSemBorda(
            Paragraph paragrafo
    ) {

        PdfPCell celula = new PdfPCell(paragrafo);

        celula.setBorder(PdfPCell.NO_BORDER);

        celula.setPadding(
                EstiloRelatorioPdf.PADDING_SEM_BORDA
        );

        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);

        return celula;
    }

    public static PdfPCell criarBloco() {

        PdfPCell celula = new PdfPCell();

        configurarBorda(celula);

        celula.setPadding(
                EstiloRelatorioPdf.PADDING_BLOCO
        );

        celula.setVerticalAlignment(Element.ALIGN_TOP);

        return celula;
    }

    public static PdfPCell criarBlocoSemBorda() {

        PdfPCell celula = criarBloco();

        celula.setBorder(PdfPCell.NO_BORDER);

        celula.setPadding(
                EstiloRelatorioPdf.PADDING_SEM_BORDA
        );

        return celula;
    }

    public static PdfPCell criarDivisoria() {

        PdfPCell celula = new PdfPCell();

        celula.setBorder(Rectangle.BOTTOM);

        celula.setBorderColor(
                EstiloRelatorioPdf.COR_BORDA
        );

        celula.setBorderWidth(
                EstiloRelatorioPdf.ESPESSURA_DIVISORIA
        );

        celula.setPadding(0f);

        celula.setFixedHeight(
                EstiloRelatorioPdf.ESPACAMENTO_DIVISORIA
        );

        return celula;
    }

    public static void configurarBorda(PdfPCell celula) {

        celula.setBorderColor(
                EstiloRelatorioPdf.COR_BORDA
        );

        celula.setBorderWidth(
                EstiloRelatorioPdf.ESPESSURA_BORDA
        );
    }

    private static PdfPCell criarCelulaBase(
            String texto,
            Font fonte,
            Color fundo,
            float padding,
            float alturaMinima
    ) {

        PdfPCell celula = new PdfPCell(
                new Phrase(texto, fonte)
        );

        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setBackgroundColor(fundo);
        celula.setPadding(padding);
        celula.setMinimumHeight(alturaMinima);

        celula.setLeading(
                EstiloRelatorioPdf.ENTRELINHA_TABELA,
                0f
        );

        configurarBorda(celula);

        return celula;
    }
}