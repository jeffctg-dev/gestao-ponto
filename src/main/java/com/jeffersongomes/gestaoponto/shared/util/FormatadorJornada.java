package com.jeffersongomes.gestaoponto.shared.util;

import com.jeffersongomes.gestaoponto.features.folha.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.features.folha.PeriodoHorarioFolhaDTO;

import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public final class FormatadorJornada {

    private static final Locale LOCALE = Locale.of("pt", "BR");

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private FormatadorJornada() {
    }

    public static List<String> formatar(
            List<DiaFolhaPontoDTO> dadosDiarios) {

        Map<DayOfWeek, DiaFolhaPontoDTO> dias = new EnumMap<>(
                DayOfWeek.class
        );

        dadosDiarios.stream()
                .sorted(Comparator.comparing(DiaFolhaPontoDTO::data))
                .forEach(dia -> dias.put(dia.diaSemana(), dia));

        return Arrays.stream(DayOfWeek.values())
                .map(diaSemana -> formatarDia(
                        diaSemana,
                        dias.get(diaSemana)
                ))
                .toList();
    }

    private static String formatarDia(
            DayOfWeek diaSemana,
            DiaFolhaPontoDTO dia) {

        String nome = diaSemana.getDisplayName(
                TextStyle.FULL,
                LOCALE
        );

        String horarios = dia == null
                ? "-"
                : dia.horariosPrevistos().stream()
                .sorted(Comparator.comparing(
                        PeriodoHorarioFolhaDTO::entrada
                ))
                .map(periodo -> List.of(
                        periodo.entrada().format(FORMATO_HORA),
                        periodo.saida().format(FORMATO_HORA)
                ))
                .flatMap(List::stream)
                .collect(Collectors.joining(" · "));

        return nome.substring(0, 1).toUpperCase(LOCALE)
                + nome.substring(1)
                + ": " + horarios;
    }
}
