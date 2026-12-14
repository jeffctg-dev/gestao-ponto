
package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

public final class CabecalhoRelatorioPdf {

    private static final Locale LOCALE =
            Locale.forLanguageTag("pt-BR");

    private CabecalhoRelatorioPdf() {
    }

    public static PdfPTable criar(
            String nomeEmpresa,
            String cnpj,
            String logradouro,
            String numero,
            String bairro,
            String municipio,
            String estado,
            YearMonth competencia
    ) {
        PdfPTable tabela = new PdfPTable(2);

        try {
            tabela.setWidths(new float[]{4f, 1f});
        } catch (DocumentException e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar o cabeçalho.", e);
        }

        tabela.setWidthPercentage(100);

        String endereco = logradouro + ", " + numero
                + " – " + bairro
                + " – " + municipio + "/" + estado;

        PdfPCell celulaEmpresa = criarCelula();

        adicionarParagrafo(celulaEmpresa, nomeEmpresa,
                EstiloRelatorioPdf.fonteSubtitulo());

        adicionarParagrafo(celulaEmpresa, "CNPJ: " + cnpj,
                EstiloRelatorioPdf.fonteConteudo());

        adicionarParagrafo(celulaEmpresa, endereco,
                EstiloRelatorioPdf.fonteConteudo());

        tabela.addCell(celulaEmpresa);

        String mes = competencia.getMonth()
                .getDisplayName(TextStyle.FULL, LOCALE)
                .toUpperCase(LOCALE);

        PdfPCell celulaCompetencia = criarCelula();
        celulaCompetencia.setHorizontalAlignment(Element.ALIGN_CENTER);
        celulaCompetencia.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph rotulo = new Paragraph(
                "COMPETÊNCIA",
                EstiloRelatorioPdf.fonteCabecalho()
        );
        rotulo.setAlignment(Element.ALIGN_CENTER);

        Paragraph mesParagrafo = new Paragraph(
                mes,
                EstiloRelatorioPdf.fonteConteudo()
        );
        mesParagrafo.setAlignment(Element.ALIGN_CENTER);

        Paragraph anoParagrafo = new Paragraph(
                String.valueOf(competencia.getYear()),
                EstiloRelatorioPdf.fonteConteudo()
        );
        anoParagrafo.setAlignment(Element.ALIGN_CENTER);

        celulaCompetencia.addElement(rotulo);
        celulaCompetencia.addElement(mesParagrafo);
        celulaCompetencia.addElement(anoParagrafo);

        tabela.addCell(celulaCompetencia);

        return tabela;
    }

    private static PdfPCell criarCelula() {
        PdfPCell celula = new PdfPCell();
        celula.setBorder(PdfPCell.NO_BORDER);
        celula.setPadding(2f);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return celula;
    }

    private static void adicionarParagrafo(
            PdfPCell celula,
            String texto,
            com.lowagie.text.Font fonte
    ) {
        Paragraph paragrafo = new Paragraph(texto, fonte);
        paragrafo.setAlignment(Element.ALIGN_LEFT);
        paragrafo.setSpacingAfter(1f);
        celula.addElement(paragrafo);
    }
}
