package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Paragraph;

public final class TextoPdf {

    private TextoPdf() {
    }

    public static Paragraph criar(String texto) {
        return new Paragraph(
                texto,
                EstiloRelatorioPdf.fonteConteudo()
        );
    }

    public static Paragraph criarRodape(String texto) {
        return new Paragraph(
                texto,
                EstiloRelatorioPdf.fonteRodape()
        );
    }
}
