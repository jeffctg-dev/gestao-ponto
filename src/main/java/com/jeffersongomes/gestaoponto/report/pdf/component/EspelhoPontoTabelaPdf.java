package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.features.folha.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EspelhoPontoTabelaPdf {

    private EspelhoPontoTabelaPdf() {
    }

    public static PdfPTable criar(
            YearMonth competencia,
            List<DiaFolhaPontoDTO> dadosDiarios
    ) {
        PdfPTable tabela = new PdfPTable(13);
        tabela.setWidthPercentage(100);

        try {
            tabela.setWidths(new float[]{
                    1.4f, 1.3f,
                    0.9f, 0.9f,
                    0.9f, 0.9f,
                    0.9f, 0.9f,
                    1.2f, 1.2f, 1.2f, 1.2f, 1.2f
            });
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar a tabela do espelho de ponto.", e);
        }

        adicionarCabecalho(tabela);

        Map<LocalDate, DiaFolhaPontoDTO> registrosPorData =
                new HashMap<>();

        for (DiaFolhaPontoDTO dia : dadosDiarios) {
            registrosPorData.put(dia.data(), dia);
        }

        LocalDate primeiroDia = competencia.atDay(1);
        LocalDate ultimoDia = competencia.atEndOfMonth();

        for (LocalDate data = primeiroDia;
             !data.isAfter(ultimoDia);
             data = data.plusDays(1)) {

            DiaFolhaPontoDTO registro = registrosPorData.get(data);

            adicionarLinhaDia(tabela, data, registro);
        }

        return tabela;
    }

    private static void adicionarCabecalho(PdfPTable tabela) {
        PdfPTable primeiraLinha = new PdfPTable(3);
        primeiraLinha.setWidthPercentage(100);

        PdfPTable segundaLinha = new PdfPTable(13);
        segundaLinha.setWidthPercentage(100);

        try {
            primeiraLinha.setWidths(new float[]{
                    2.7f, 5.4f, 6f
            });

            segundaLinha.setWidths(new float[]{
                    1.4f, 1.3f,
                    0.9f, 0.9f,
                    0.9f, 0.9f,
                    0.9f, 0.9f,
                    1.2f, 1.2f, 1.2f, 1.2f, 1.2f
            });
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Não foi possível configurar os cabeçalhos.", e);
        }

        primeiraLinha.addCell(criarCabecalho("Dia"));
        primeiraLinha.addCell(criarCabecalho("Marcações"));
        primeiraLinha.addCell(criarCabecalho("Horas"));

        String[] cabecalhos = {
                "Data",
                "Dia da semana",
                "Ent. 1",
                "Saída 1",
                "Ent. 2",
                "Saída 2",
                "Ent. 3",
                "Saída 3",
                "Previstas",
                "Trabalhadas",
                "Excedentes",
                "Abonadas",
                "Devidas"
        };

        for (String cabecalho : cabecalhos) {
            segundaLinha.addCell(criarCabecalho(cabecalho));
        }

        PdfPCell celulaPrimeiraLinha = new PdfPCell(primeiraLinha);
        celulaPrimeiraLinha.setColspan(13);
        celulaPrimeiraLinha.setPadding(0);
        celulaPrimeiraLinha.setBorder(PdfPCell.NO_BORDER);
        tabela.addCell(celulaPrimeiraLinha);

        PdfPCell celulaSegundaLinha = new PdfPCell(segundaLinha);
        celulaSegundaLinha.setColspan(13);
        celulaSegundaLinha.setPadding(0);
        celulaSegundaLinha.setBorder(PdfPCell.NO_BORDER);
        tabela.addCell(celulaSegundaLinha);
    }

    private static void adicionarLinhaDia(
            PdfPTable tabela,
            LocalDate data,
            DiaFolhaPontoDTO registro
    ) {
        adicionarCelula(tabela, data.toString().substring(8, 10) + "/"
                + data.toString().substring(5, 7));

        adicionarCelula(tabela, abreviarDiaSemana(data.getDayOfWeek()));

        List<java.time.LocalTime> marcacoes =
                registro == null ? List.of() : registro.marcacoes();

        if (marcacoes.size() > 6) {
            throw new IllegalArgumentException(
                    "Mais de seis marcações encontradas em " + data);
        }

        for (int i = 0; i < 6; i++) {
            String horario = i < marcacoes.size()
                    ? marcacoes.get(i).toString().substring(0, 5)
                    : "";

            adicionarCelula(tabela, horario);
        }

        if (registro == null) {
            for (int i = 0; i < 5; i++) {
                adicionarCelula(tabela, "—");
            }
            return;
        }

        adicionarCelula(tabela, formatarHoras(registro.horasPrevistas()));
        adicionarCelula(tabela, formatarHoras(registro.horasTrabalhadas()));
        adicionarCelula(tabela, formatarHoras(registro.horasExcedentes()));
        adicionarCelula(tabela, formatarHoras(registro.horasAbonadas()));
        adicionarCelula(tabela, formatarHoras(registro.horasDevidas()));
    }

    private static String abreviarDiaSemana(DayOfWeek dia) {
        return dia.getDisplayName(
                TextStyle.SHORT,
                Locale.forLanguageTag("pt-BR")
        );
    }

    private static String formatarHoras(int minutos) {
        long valor = Math.abs((long) minutos);
        String sinal = minutos < 0 ? "-" : "";

        return String.format(
                "%s%02d:%02d",
                sinal,
                valor / 60,
                valor % 60
        );
    }

    private static void adicionarCelula(
            PdfPTable tabela,
            String texto
    ) {
        PdfPCell celula = new PdfPCell(
                new Phrase(texto, EstiloRelatorioPdf.fonteConteudo())
        );

        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setPadding(EstiloRelatorioPdf.PADDING_CELULA);

        tabela.addCell(celula);
    }

    private static PdfPCell criarCabecalho(String texto) {
        PdfPCell celula = new PdfPCell(
                new Phrase(texto, EstiloRelatorioPdf.fonteCabecalho())
        );

        celula.setHorizontalAlignment(Element.ALIGN_CENTER);
        celula.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celula.setPadding(EstiloRelatorioPdf.PADDING_CABECALHO);

        return celula;
    }
}
