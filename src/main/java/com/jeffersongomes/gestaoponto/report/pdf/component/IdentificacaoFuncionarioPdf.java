
package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public final class IdentificacaoFuncionarioPdf {

    private IdentificacaoFuncionarioPdf() {
    }

    public static PdfPTable criar(
            String nome,
            String nomeSocial,
            String matricula,
            String cargo,
            String funcao,
            String dataEntrada,
            String dataSaida,
            List<String> jornada
    ) {
        PdfPTable tabela = new PdfPTable(2);
        tabela.setWidthPercentage(100);

        try {
            tabela.setWidths(new float[]{1, 1});
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar a identificação.", e);
        }

        tabela.addCell(criarBloco(
                "DADOS DO FUNCIONÁRIO",
                List.of(
                        "Nome: " + nome,
                        "Nome social: " + valorOuTraco(nomeSocial),
                        "Matrícula: " + matricula,
                        "Cargo: " + cargo,
                        "Função: " + valorOuTraco(funcao),
                        "Entrada: " + dataEntrada,
                        "Saída: " + valorOuTraco(dataSaida)
                )
        ));

        tabela.addCell(criarBlocoJornada(jornada));

        return tabela;
    }

    private static PdfPCell criarBloco(
            String titulo,
            List<String> linhas
    ) {
        PdfPCell celula = new PdfPCell();
        celula.setBorder(PdfPCell.NO_BORDER);
        celula.setPadding(0f);
        celula.setVerticalAlignment(Element.ALIGN_TOP);

        Paragraph paragrafoTitulo = new Paragraph(
                titulo,
                EstiloRelatorioPdf.fonteCabecalho()
        );
        paragrafoTitulo.setLeading(10f);
        paragrafoTitulo.setSpacingAfter(1f);
        celula.addElement(paragrafoTitulo);

        PdfPTable tabelaDados = new PdfPTable(1);
        tabelaDados.setWidthPercentage(100);

        for (String linha : linhas) {
            PdfPCell celulaLinha = new PdfPCell(
                    criarLinhaComRotulo(linha)
            );
            celulaLinha.setBorder(PdfPCell.NO_BORDER);
            celulaLinha.setPadding(0f);
            tabelaDados.addCell(celulaLinha);
        }

        celula.addElement(tabelaDados);

        return celula;
    }

    private static Paragraph criarLinhaComRotulo(String texto) {
        int separador = texto.indexOf(':');

        Paragraph paragrafo = new Paragraph();
        paragrafo.setFont(EstiloRelatorioPdf.fonteConteudo());

        if (separador >= 0) {
            String rotulo = texto.substring(0, separador + 1);
            String valor = texto.substring(separador + 1);

            paragrafo.add(new Phrase(
                    rotulo,
                    EstiloRelatorioPdf.fonteCabecalho()
            ));

            paragrafo.add(new Phrase(
                    valor,
                    EstiloRelatorioPdf.fonteConteudo()
            ));
        } else {
            paragrafo.add(new Phrase(
                    texto,
                    EstiloRelatorioPdf.fonteConteudo()
            ));
        }

        paragrafo.setLeading(10f);
        paragrafo.setSpacingBefore(0f);
        paragrafo.setSpacingAfter(0f);

        return paragrafo;
    }

    private static String valorOuTraco(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }

    private static PdfPCell criarBlocoJornada(List<String> jornada) {
        PdfPCell celula = new PdfPCell();
        celula.setBorder(PdfPCell.NO_BORDER);
        celula.setPadding(0f);
        celula.setVerticalAlignment(Element.ALIGN_TOP);

        Paragraph titulo = new Paragraph(
                "JORNADA DE TRABALHO",
                EstiloRelatorioPdf.fonteCabecalho()
        );
        titulo.setLeading(10f);
        titulo.setSpacingAfter(1f);
        celula.addElement(titulo);

        PdfPTable tabelaJornada = new PdfPTable(2);

        try {
            tabelaJornada.setWidths(new float[]{1.2f, 3.8f});
        } catch (DocumentException e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar a jornada.", e);
        }

        tabelaJornada.setWidthPercentage(100);
        tabelaJornada.setSpacingBefore(0f);
        tabelaJornada.setSpacingAfter(0f);

        for (String linha : jornada) {
            String[] partes = linha.split(":", 2);

            String dia = partes[0].trim();
            String horarios = partes.length > 1
                    ? partes[1].trim()
                    : "—";

            PdfPCell celulaDia = criarCelulaJornada(dia);
            PdfPCell celulaHorarios = criarCelulaJornada(horarios);

            tabelaJornada.addCell(celulaDia);
            tabelaJornada.addCell(celulaHorarios);
        }

        celula.addElement(tabelaJornada);

        return celula;
    }

    private static PdfPCell criarCelulaJornada(String texto) {
        Paragraph paragrafo = new Paragraph(
                texto,
                EstiloRelatorioPdf.fonteConteudo()
        );
        paragrafo.setLeading(10f);
        paragrafo.setSpacingBefore(0f);
        paragrafo.setSpacingAfter(0f);

        PdfPCell celula = new PdfPCell(paragrafo);
        celula.setBorder(PdfPCell.NO_BORDER);
        celula.setPadding(0f);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);

        return celula;
    }

}
