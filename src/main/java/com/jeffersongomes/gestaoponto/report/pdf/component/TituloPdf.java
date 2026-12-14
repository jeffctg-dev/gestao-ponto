package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Paragraph;

public final class TituloPdf {

    private TituloPdf() {
    }

    public static Paragraph criarPrincipal(String texto) {
        return new Paragraph(
                texto,
                EstiloRelatorioPdf.fonteTitulo()
        );
    }

    public static Paragraph criarSecao(String texto) {
        return new Paragraph(
                texto,
                EstiloRelatorioPdf.fonteSubtitulo()
        );
    }
}