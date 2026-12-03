package com.jeffersongomes.gestaoponto.dto;

import java.time.LocalTime;

public record HorarioDiario(
        LocalTime entrada,
        LocalTime saida
) {}
