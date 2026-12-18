
package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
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

        PdfPTable tabela = TabelaPdf.criar(
                LayoutEspelhoPontoPdf.largurasCabecalho()
        );

        adicionarEmpresa(
                tabela,
                nomeEmpresa,
                cnpj,
                logradouro,
                numero,
                bairro,
                municipio,
                estado
        );

        PdfPCell divisoria = TabelaPdf.criarDivisoria();
        divisoria.setColspan(2);

        tabela.addCell(divisoria);

        adicionarTitulo(tabela);
        adicionarCompetencia(tabela, competencia);

        tabela.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_SECAO
        );

        return tabela;
    }

    private static void adicionarEmpresa(
            PdfPTable tabela,
            String nomeEmpresa,
            String cnpj,
            String logradouro,
            String numero,
            String bairro,
            String municipio,
            String estado
    ) {

        PdfPCell celula = TabelaPdf.criarBlocoSemBorda();

        celula.setColspan(2);

        Paragraph nome = TextoPdf.criar(
                nomeEmpresa,
                EstiloRelatorioPdf.fonteSubtitulo()
        );

        nome.setLeading(
                EstiloRelatorioPdf.ENTRELINHA_SUBTITULO
        );

        String endereco = logradouro + ", " + numero
                + " – " + bairro
                + " – " + municipio + "/" + estado;

        celula.addElement(nome);

        celula.addElement(
                TextoPdf.criar("CNPJ: " + cnpj)
        );

        celula.addElement(
                TextoPdf.criar(endereco)
        );

        tabela.addCell(celula);
    }

    private static void adicionarTitulo(PdfPTable tabela) {

        PdfPCell celula = TabelaPdf.criarBlocoSemBorda();

        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Paragraph titulo =
                TituloPdf.criarPrincipal("ESPELHO DE PONTO");

        celula.addElement(titulo);

        tabela.addCell(celula);
    }

    private static void adicionarCompetencia(
            PdfPTable tabela,
            YearMonth competencia
    ) {

        PdfPCell celula = TabelaPdf.criarBlocoSemBorda();

        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);

        String mes = competencia.getMonth()
                .getDisplayName(TextStyle.FULL, LOCALE);

        mes = mes.substring(0, 1).toUpperCase(LOCALE)
                + mes.substring(1);

        Paragraph rotulo = TextoPdf.criar(
                "COMPETÊNCIA",
                EstiloRelatorioPdf.fonteCabecalho()
        );

        rotulo.setAlignment(Element.ALIGN_RIGHT);

        Paragraph valor = TextoPdf.criar(
                mes + " / " + competencia.getYear(),
                EstiloRelatorioPdf.fonteSubtitulo()
        );

        valor.setAlignment(Element.ALIGN_RIGHT);

        valor.setLeading(
                EstiloRelatorioPdf.ENTRELINHA_SUBTITULO
        );

        celula.addElement(rotulo);
        celula.addElement(valor);

        tabela.addCell(celula);
    }
}