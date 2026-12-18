package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public final class JornadaTrabalhoPdf {

    private JornadaTrabalhoPdf() {
    }

    public static PdfPTable criar(
            String tipoEscala,
            List<String> jornada
    ) {

        PdfPTable tabela = TabelaPdf.criar(
                LayoutEspelhoPontoPdf.largurasJornada()
        );

        adicionarTipoEscala(tabela, tipoEscala);
        adicionarDivisoria(tabela);

        for (String linha : jornada) {

            String[] partes = linha.split(":", 2);

            String dia = partes[0].trim();

            String horarios = partes.length > 1
                    ? partes[1].trim()
                    : "—";

            adicionarLinha(tabela, dia, horarios);
        }

        return tabela;
    }

    private static void adicionarTipoEscala(
            PdfPTable tabela,
            String tipoEscala
    ) {

        Paragraph paragrafo = TextoPdf.criar(
                tipoEscala,
                EstiloRelatorioPdf.fonteRotulo()
        );

        PdfPCell celula =
                TabelaPdf.criarCelulaSemBorda(paragrafo);

        celula.setColspan(2);

        celula.setPaddingBottom(
                EstiloRelatorioPdf.ESPACAMENTO_INTERNO
        );

        tabela.addCell(celula);
    }

    private static void adicionarDivisoria(
            PdfPTable tabela
    ) {

        PdfPCell divisoria = TabelaPdf.criarDivisoria();

        divisoria.setColspan(2);

        tabela.addCell(divisoria);
    }

    private static void adicionarLinha(
            PdfPTable tabela,
            String dia,
            String horarios
    ) {

        tabela.addCell(
                criarCelula(dia, Element.ALIGN_LEFT)
        );

        tabela.addCell(
                criarCelula(horarios, Element.ALIGN_RIGHT)
        );
    }

    private static PdfPCell criarCelula(
            String texto,
            int alinhamento
    ) {

        Paragraph paragrafo = TextoPdf.criar(texto);

        paragrafo.setAlignment(alinhamento);

        paragrafo.setLeading(
                EstiloRelatorioPdf.ALTURA_LINHA_JORNADA
        );

        PdfPCell celula =
                TabelaPdf.criarCelulaSemBorda(paragrafo);

        celula.setHorizontalAlignment(alinhamento);

        celula.setMinimumHeight(
                EstiloRelatorioPdf.ALTURA_LINHA_JORNADA
        );

        return celula;
    }
}
