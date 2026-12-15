
package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.features.folha.VinculoDiaDTO;

import java.time.LocalDate;
import java.util.List;

public record FuncionarioFechamentoDTO(
        Long funcionarioId,
        String nome,
        String nomeSocial,
        String cargoAtual,
        LocalDate dataEntradaCargo,
        LocalDate dataSaidaCargo,
        String funcaoAtual,
        String idPonto,
        List<VinculoDiaDTO> dias
) {
    public FuncionarioFechamentoDTO {
        dias = List.copyOf(dias);
    }
}
