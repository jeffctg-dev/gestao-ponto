package com.jeffersongomes.gestaoponto.shared.util;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

public final class DateTimeUtils {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter TIME_WITH_SECONDS_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final DateTimeFormatter TIME_WITHOUT_SECONDS_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");


    private static final Locale LOCALE_PT_BR = new Locale("pt", "BR");

    private DateTimeUtils() {
    }

    public static String formatarDuracaoEmMinutos(Duration duracao) {
        if (duracao == null || duracao.isZero()) return "0 min";

        long minutos = duracao.toMinutes();
        return minutos + " min";
    }

    // Formata LocalDateTime no padrão yyyy-MM-dd HH:mm:ss
    public static String formatarDataHora(LocalDateTime dataHora) {
        return dataHora.format(DATE_TIME_FORMATTER);
    }

    // Converte string para LocalDateTime
    public static LocalDateTime parseDataHora(String dataHora) {
        return LocalDateTime.parse(dataHora, DATE_TIME_FORMATTER);
    }

    // Formata LocalDate no padrão dd/MM/yyyy
    public static String formatarData(LocalDate data) {
        return data.format(DATE_FORMATTER);
    }

    // Formata DayOfWeek para o nome do dia da semana em português
    public static String formatarDiaSemana(DayOfWeek diaSemana) {
        String nomeCompleto = diaSemana.getDisplayName(TextStyle.FULL, LOCALE_PT_BR);
        String nomeSemFeira = nomeCompleto.replace("-feira", "").trim();
        return nomeSemFeira.substring(0, 1).toUpperCase() + nomeSemFeira.substring(1).toLowerCase();
    }

    public static String formatDurationAsText(Duration duration) {
        if (duration == null) {
            return "";
        }

        long totalMinutes = duration.toMinutes();
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        return String.format("%d h %02d min", hours, minutes);
    }

    public static String formatDurationAsHHmm(Duration duration) {
        if (duration == null) {
            return "";
        }

        boolean negative = duration.isNegative();

        long totalMinutes = Math.abs(duration.toMinutes());
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        return (negative ? "-" : "")
                + String.format("%02d:%02d", hours, minutes);
    }



    public static LocalTime ResultSetToLocalTimeOrNull(ResultSet rs, String column) throws SQLException {
        String timeString = rs.getString(column);  // Usando getString para garantir que o valor seja lido corretamente
        return timeString != null ? LocalTime.parse(timeString) : null;  // Usando LocalTime.parse para o formato HH:mm:ss
    }


    public static String formatarHora(LocalTime hora) {
        return hora != null ? hora.format(TIME_WITH_SECONDS_FORMATTER) : null;
    }

//    public static LocalTime formatarHoraSemSegundos(LocalTime hora) {
//        return hora != null ? hora.format(TIME_WITH_SECONDS_FORMATTER) : null;
//    }

    public static String formatarHoraSemSegundos(LocalTime hora) {
        return hora != null ? hora.format(TIME_WITHOUT_SECONDS_FORMATTER) : null;
    }

    // Tenta converter uma string para LocalTime, retornando null em caso de erro
    public static LocalTime tryParseHora(String horaString) {
        if (horaString == null || horaString.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(horaString);
        } catch (DateTimeParseException e) {
            return null; // Retorna null caso a conversão falhe
        }
    }

    public static String nomeMes(int numeroMes) {
        try {
            Month mes = Month.of(numeroMes);
            return mes.getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        } catch (Exception e) {
            return "Mês inválido";
        }
    }

    public static boolean isNotFutureDate(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("A data não pode ser nula");
        }
        LocalDate hoje = LocalDate.now();
        return !data.isAfter(hoje); // true se data <= hoje
    }

    public static boolean isAfterOrEqual(LocalDate data1, LocalDate data2) {
        if (data1 == null || data2 == null) {
            throw new IllegalArgumentException("As datas não podem ser nulas");
        }
        return !data1.isBefore(data2); // true se data1 >= data2
    }

    public static Duration parseStringToDurationOfMinutes(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        try {
            long minutes = Long.parseLong(text.trim());
            return Duration.ofMinutes(minutes);
        } catch (NumberFormatException e) {
            return null;
        }
    }

}