
package com.jeffersongomes.gestaoponto.dto;

import java.util.List;

public record FuncionarioFechamentoDTO(
        Long funcionarioId,
        String nome,
        String nomeSocial,
        String idPonto,
        List<VinculoDiaDTO> dias
) {
    public FuncionarioFechamentoDTO {
        dias = List.copyOf(dias);
    }
}
