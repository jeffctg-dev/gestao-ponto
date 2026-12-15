package com.jeffersongomes.gestaoponto.features.folha;

import java.time.LocalTime;

public record PeriodoHorarioFolhaDTO(
        LocalTime entrada,
        LocalTime saida
) {
}
