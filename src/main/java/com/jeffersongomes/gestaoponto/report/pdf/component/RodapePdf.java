package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

public final class RodapePdf extends PdfPageEventHelper {

    private final String texto;

    public RodapePdf(String texto) {
        this.texto = texto;
    }

    @Override
    public void onEndPage(
            PdfWriter writer,
            Document documento
    ) {

        PdfContentByte canvas = writer.getDirectContent();

        float esquerda = documento.left();
        float direita = documento.right();

        float posicaoY = documento.bottom()
                - EstiloRelatorioPdf.DISTANCIA_RODAPE;

        float linhaY = posicaoY
                + EstiloRelatorioPdf.FONTE_RODAPE
                + EstiloRelatorioPdf.ESPACAMENTO_LINHA_RODAPE;

        canvas.saveState();

        canvas.setColorStroke(
                EstiloRelatorioPdf.COR_BORDA
        );

        canvas.setLineWidth(
                EstiloRelatorioPdf.ESPESSURA_BORDA
        );

        canvas.moveTo(esquerda, linhaY);
        canvas.lineTo(direita, linhaY);
        canvas.stroke();

        canvas.restoreState();

        ColumnText.showTextAligned(
                canvas,
                Element.ALIGN_LEFT,
                new Phrase(
                        texto,
                        EstiloRelatorioPdf.fonteRodape()
                ),
                esquerda,
                posicaoY,
                0
        );

        ColumnText.showTextAligned(
                canvas,
                Element.ALIGN_RIGHT,
                new Phrase(
                        "Página " + writer.getPageNumber(),
                        EstiloRelatorioPdf.fonteRodape()
                ),
                direita,
                posicaoY,
                0
        );
    }
}
