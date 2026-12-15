package com.jeffersongomes.gestaoponto.features.folha;

import com.jeffersongomes.gestaoponto.features.funcionario.VinculoCargo;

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
        VinculoCargo.RegimeContratacao regimeContratacao,
        String cargo,
        String funcao,

        List<PeriodoHorarioFolhaDTO> horariosPrevistos,
        List<LocalTime> marcacoes,

        int horasPrevistas,
        int horasTrabalhadas,
        int horasExcedentes,
        int horasAbonadas,
        int horasDevidas,

        FolhaPonto.SituacaoDia situacao
) {
    public DiaFolhaPontoDTO {
        horariosPrevistos = List.copyOf(horariosPrevistos);
        marcacoes = List.copyOf(marcacoes);
    }
}
