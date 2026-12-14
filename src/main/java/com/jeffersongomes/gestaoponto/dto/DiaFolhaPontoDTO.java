package com.jeffersongomes.gestaoponto.dto;

import com.jeffersongomes.gestaoponto.enums.RegimeContratacao;
import com.jeffersongomes.gestaoponto.enums.SituacaoDia;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record DiaFolhaPontoDTO(
        LocalDate data,
        DayOfWeek diaSemana,

        Long vinculoCargoId,
        Long vinculoFuncaoId,

        String matricula,
        RegimeContratacao regimeContratacao,
        String cargo,
        String funcao,

        List<PeriodoHorarioFolhaDTO> horariosPrevistos,
        List<LocalTime> marcacoes,

        int horasPrevistas,
        int horasTrabalhadas,
        int horasExcedentes,
        int horasAbonadas,
        int horasDevidas,

        SituacaoDia situacao
) {
    public DiaFolhaPontoDTO {
        horariosPrevistos = List.copyOf(horariosPrevistos);
        marcacoes = List.copyOf(marcacoes);
    }
}
