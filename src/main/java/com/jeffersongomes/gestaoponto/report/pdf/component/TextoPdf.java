package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;

public final class TextoPdf {

    private TextoPdf() {
    }

    public static Paragraph criar(String texto) {

        return criar(
                texto,
                EstiloRelatorioPdf.fonteConteudo()
        );
    }

    public static Paragraph criar(
            String texto,
            Font fonte
    ) {

        Paragraph paragrafo = new Paragraph(texto, fonte);

        configurar(paragrafo);

        return paragrafo;
    }

    public static Paragraph criarCentralizado(
            String texto,
            Font fonte
    ) {

        Paragraph paragrafo = criar(texto, fonte);

        paragrafo.setAlignment(Element.ALIGN_CENTER);

        return paragrafo;
    }

    public static Paragraph criarComRotulo(
            String rotulo,
            String valor
    ) {

        Paragraph paragrafo = new Paragraph();

        paragrafo.add(new Phrase(
                rotulo + ": ",
                EstiloRelatorioPdf.fonteRotulo()
        ));

        paragrafo.add(new Phrase(
                valor,
                EstiloRelatorioPdf.fonteConteudo()
        ));

        configurar(paragrafo);

        return paragrafo;
    }

    public static Paragraph criarRodape(String texto) {

        return criar(
                texto,
                EstiloRelatorioPdf.fonteRodape()
        );
    }

    private static void configurar(Paragraph paragrafo) {

        paragrafo.setAlignment(Element.ALIGN_LEFT);

        paragrafo.setLeading(
                EstiloRelatorioPdf.ENTRELINHA_CONTEUDO
        );

        paragrafo.setSpacingBefore(0f);

        paragrafo.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_PARAGRAFO
        );
    }
}
