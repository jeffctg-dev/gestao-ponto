package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Paragraph;

public final class TituloPdf {

    private TituloPdf() {
    }

    public static Paragraph criarPrincipal(String texto) {

        Paragraph titulo = TextoPdf.criar(
                texto,
                EstiloRelatorioPdf.fonteTitulo()
        );

        titulo.setLeading(
                EstiloRelatorioPdf.ENTRELINHA_TITULO
        );

        titulo.setSpacingBefore(
                EstiloRelatorioPdf.ESPACAMENTO_TITULO
        );

        titulo.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_TITULO
        );

        return titulo;
    }

    public static Paragraph criarSecao(String texto) {

        Paragraph titulo = TextoPdf.criar(
                texto,
                EstiloRelatorioPdf.fonteSecao()
        );

        titulo.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_INTERNO
        );

        return titulo;
    }
}