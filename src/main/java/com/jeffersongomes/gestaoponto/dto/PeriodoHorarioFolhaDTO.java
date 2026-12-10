package com.jeffersongomes.gestaoponto.dto;

import java.time.LocalTime;

public record PeriodoHorarioFolhaDTO(
        LocalTime entrada,
        LocalTime saida
) {
}
