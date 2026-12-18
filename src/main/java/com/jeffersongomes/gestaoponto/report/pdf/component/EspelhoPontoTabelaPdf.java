package com.jeffersongomes.gestaoponto.report.pdf.component;

import com.jeffersongomes.gestaoponto.features.folha.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.report.pdf.EstiloRelatorioPdf;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EspelhoPontoTabelaPdf {

    private static final Locale LOCALE =
            Locale.forLanguageTag("pt-BR");

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM");

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final String TRACO = "—";

    private EspelhoPontoTabelaPdf() {
    }

    public static PdfPTable criar(
            YearMonth competencia,
            List<DiaFolhaPontoDTO> dadosDiarios
    ) {

        PdfPTable tabela = TabelaPdf.criar(
                LayoutEspelhoPontoPdf.largurasTabelaPrincipal()
        );

        adicionarCabecalho(tabela);

        tabela.setHeaderRows(2);

        Map<LocalDate, DiaFolhaPontoDTO> registrosPorData =
                new HashMap<>();

        for (DiaFolhaPontoDTO dia : dadosDiarios) {
            registrosPorData.put(dia.data(), dia);
        }

        long totalPrevistas = 0;
        long totalTrabalhadas = 0;
        long totalExcedentes = 0;
        long totalAbonadas = 0;
        long totalDevidas = 0;

        for (int dia = 1;
             dia <= competencia.lengthOfMonth();
             dia++) {

            LocalDate data = competencia.atDay(dia);

            DiaFolhaPontoDTO registro =
                    registrosPorData.get(data);

            adicionarLinhaDia(tabela, data, registro);

            if (registro != null) {

                totalPrevistas += registro.horasPrevistas();

                totalTrabalhadas += registro.horasTrabalhadas();

                totalExcedentes += registro.horasExcedentes();

                totalAbonadas += registro.horasAbonadas();

                totalDevidas += registro.horasDevidas();
            }
        }

        adicionarTotalizadores(
                tabela,
                totalPrevistas,
                totalTrabalhadas,
                totalExcedentes,
                totalAbonadas,
                totalDevidas
        );

        tabela.setSpacingAfter(
                EstiloRelatorioPdf.ESPACAMENTO_SECAO
        );

        return tabela;
    }

    private static void adicionarCabecalho(
            PdfPTable tabela
    ) {

        PdfPCell data = TabelaPdf.criarCabecalho("Data");
        data.setRowspan(2);

        PdfPCell dia = TabelaPdf.criarCabecalho("Dia");
        dia.setRowspan(2);

        PdfPCell marcacoes =
                TabelaPdf.criarCabecalho("Marcações");

        marcacoes.setColspan(
                LayoutEspelhoPontoPdf.QUANTIDADE_MARCACOES
        );

        PdfPCell horas =
                TabelaPdf.criarCabecalho("Horas");

        horas.setColspan(
                LayoutEspelhoPontoPdf.QUANTIDADE_COLUNAS_HORAS
        );

        tabela.addCell(data);
        tabela.addCell(dia);
        tabela.addCell(marcacoes);
        tabela.addCell(horas);

        String[] cabecalhos = {
                "Ent. 1",
                "Saí. 1",
                "Ent. 2",
                "Saí. 2",
                "Ent. 3",
                "Saí. 3",
                "Previstas",
                "Trabalhadas",
                "Excedentes",
                "Abonadas",
                "Devidas"
        };

        for (String cabecalho : cabecalhos) {

            tabela.addCell(
                    TabelaPdf.criarCabecalho(cabecalho)
            );
        }
    }

    private static void adicionarLinhaDia(
            PdfPTable tabela,
            LocalDate data,
            DiaFolhaPontoDTO registro
    ) {

        Color fundo = definirFundo(data, registro);

        adicionarCelula(
                tabela,
                data.format(FORMATO_DATA),
                fundo
        );

        adicionarCelula(
                tabela,
                abreviarDiaSemana(data.getDayOfWeek()),
                fundo
        );

        adicionarMarcacoes(tabela, data, registro, fundo);

        adicionarHoras(tabela, registro, fundo);
    }

    private static void adicionarMarcacoes(
            PdfPTable tabela,
            LocalDate data,
            DiaFolhaPontoDTO registro,
            Color fundo
    ) {

        List<LocalTime> marcacoes = registro == null
                ? List.of()
                : registro.marcacoes();

        int quantidade =
                LayoutEspelhoPontoPdf.QUANTIDADE_MARCACOES;

        if (marcacoes.size() > quantidade) {

            throw new IllegalArgumentException(
                    "Mais de seis marcações encontradas em "
                            + data
            );
        }

        for (int i = 0; i < quantidade; i++) {

            String horario = i < marcacoes.size()
                    ? marcacoes.get(i).format(FORMATO_HORA)
                    : TRACO;

            adicionarCelula(tabela, horario, fundo);
        }

        // TODO: apresentar datas especiais, ausências
        // e ocorrências no espaço das marcações,
        // sem ocultar marcações efetivamente realizadas.
    }

    private static void adicionarHoras(
            PdfPTable tabela,
            DiaFolhaPontoDTO registro,
            Color fundo
    ) {

        if (registro == null) {

            for (int i = 0;
                 i < LayoutEspelhoPontoPdf.QUANTIDADE_COLUNAS_HORAS;
                 i++) {

                adicionarCelula(tabela, TRACO, fundo);
            }

            return;
        }

        boolean possuiHorarioPrevisto =
                registro.horasPrevistas() > 0;

        adicionarCelula(
                tabela,
                formatarHorasOuTraco(
                        registro.horasPrevistas()
                ),
                fundo
        );

        String trabalhadas = possuiHorarioPrevisto
                ? formatarHoras(registro.horasTrabalhadas())
                : formatarHorasOuTraco(
                registro.horasTrabalhadas()
        );

        adicionarCelula(tabela, trabalhadas, fundo);

        adicionarCelula(
                tabela,
                formatarHorasOuTraco(
                        registro.horasExcedentes()
                ),
                fundo
        );

        adicionarCelula(
                tabela,
                formatarHorasOuTraco(
                        registro.horasAbonadas()
                ),
                fundo
        );

        adicionarCelula(
                tabela,
                formatarHorasOuTraco(
                        registro.horasDevidas()
                ),
                fundo
        );
    }

    private static void adicionarTotalizadores(
            PdfPTable tabela,
            long previstas,
            long trabalhadas,
            long excedentes,
            long abonadas,
            long devidas
    ) {

        PdfPCell rotulo = TabelaPdf.criarTotalizador(
                "TOTAL DA COMPETÊNCIA"
        );

        rotulo.setColspan(
                2 + LayoutEspelhoPontoPdf.QUANTIDADE_MARCACOES
        );

        tabela.addCell(rotulo);

        long[] totais = {
                previstas,
                trabalhadas,
                excedentes,
                abonadas,
                devidas
        };

        for (long total : totais) {

            tabela.addCell(
                    TabelaPdf.criarTotalizador(
                            formatarHoras(total)
                    )
            );
        }
    }

    private static Color definirFundo(
            LocalDate data,
            DiaFolhaPontoDTO registro
    ) {

        if (registro != null
                && registro.horasPrevistas() == 0
                && registro.marcacoes().isEmpty()
                && registro.horasTrabalhadas() == 0) {

            return EstiloRelatorioPdf.COR_DIA_NAO_TRABALHAVEL;
        }

        return data.getDayOfMonth() % 2 == 0
                ? EstiloRelatorioPdf.COR_LINHA_ALTERNADA
                : EstiloRelatorioPdf.COR_FUNDO;
    }

    private static String abreviarDiaSemana(DayOfWeek dia) {

        String texto = dia.getDisplayName(
                TextStyle.SHORT,
                LOCALE
        ).replace(".", "");

        return texto.substring(0, 1).toUpperCase(LOCALE)
                + texto.substring(1);
    }

    private static String formatarHorasOuTraco(long minutos) {

        return minutos == 0
                ? TRACO
                : formatarHoras(minutos);
    }

    private static String formatarHoras(long minutos) {

        long valor = Math.abs(minutos);

        String sinal = minutos < 0 ? "-" : "";

        return String.format(
                Locale.ROOT,
                "%s%02d:%02d",
                sinal,
                valor / 60,
                valor % 60
        );
    }

    private static void adicionarCelula(
            PdfPTable tabela,
            String texto,
            Color fundo
    ) {

        tabela.addCell(
                TabelaPdf.criarCelula(texto, fundo)
        );
    }
}