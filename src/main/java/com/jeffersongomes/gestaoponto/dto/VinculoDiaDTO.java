
package com.jeffersongomes.gestaoponto.dto;


import com.jeffersongomes.gestaoponto.enums.RegimeContratacao;

import java.time.LocalDate;

public record VinculoDiaDTO(
        LocalDate data,
        Long vinculoCargoId,
        Long vinculoFuncaoId,
        String matricula,
        RegimeContratacao regimeContratacao,
        Long cargoId,
        String cargo,
        Long funcaoId,
        String funcao
) {
}
