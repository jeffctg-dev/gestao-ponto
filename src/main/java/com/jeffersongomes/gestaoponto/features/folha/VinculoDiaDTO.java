
package com.jeffersongomes.gestaoponto.features.folha;


import com.jeffersongomes.gestaoponto.features.funcionario.VinculoCargo;

import java.time.LocalDate;

public record VinculoDiaDTO(
        LocalDate data,
        Long vinculoCargoId,
        Long vinculoFuncaoId,
        String matricula,
        VinculoCargo.RegimeContratacao regimeContratacao,
        Long cargoId,
        String cargo,
        Long funcaoId,
        String funcao
) {
}
