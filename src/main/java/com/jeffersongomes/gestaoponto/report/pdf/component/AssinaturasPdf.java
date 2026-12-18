package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

public final class AssinaturasPdf {

    private AssinaturasPdf() {
    }

    public static PdfPTable criar() {

        PdfPTable tabela = TabelaPdf.criar(
                LayoutEspelhoPontoPdf.largurasAssinaturas()
        );

        tabela.addCell(
                criarAssinatura("Funcionário")
        );

        tabela.addCell(
                criarAssinatura("Responsável")
        );

        tabela.setKeepTogether(true);

        return tabela;
    }

    private static PdfPCell criarAssinatura(String rotulo) {

        PdfPCell bloco = TabelaPdf.criarBlocoSemBorda();

        bloco.setPaddingLeft(
                EstiloRelatorioPdf.RECUO_ASSINATURA
        );

        bloco.setPaddingRight(
                EstiloRelatorioPdf.RECUO_ASSINATURA
        );

        PdfPTable tabela = TabelaPdf.criar(1f);

        PdfPCell linha = new PdfPCell();

        linha.setBorder(Rectangle.BOTTOM);

        linha.setBorderColor(
                EstiloRelatorioPdf.COR_TEXTO_SECUNDARIO
        );

        linha.setBorderWidth(
                EstiloRelatorioPdf.ESPESSURA_DIVISORIA
        );

        linha.setFixedHeight(
                EstiloRelatorioPdf.ALTURA_AREA_ASSINATURA
        );

        tabela.addCell(linha);

        Paragraph texto = TextoPdf.criar(rotulo);

        texto.setAlignment(Element.ALIGN_CENTER);

        PdfPCell legenda =
                TabelaPdf.criarCelulaSemBorda(texto);

        legenda.setPaddingTop(
                EstiloRelatorioPdf.ESPACAMENTO_INTERNO
        );

        tabela.addCell(legenda);

        bloco.addElement(tabela);

        return bloco;
    }
}
