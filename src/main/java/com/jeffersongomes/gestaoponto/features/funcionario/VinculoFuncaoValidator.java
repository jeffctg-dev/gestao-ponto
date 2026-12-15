package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class VinculoFuncaoValidator extends Validator<VinculoFuncao> {

    @Override
    public void validar(VinculoFuncao objeto) {
        check(objeto.getVinculoCargoId() ==  null, "Cargo é obrigatório!");
        check(objeto.getFuncaoId() ==  null, "Função é obrigatória!");
        check(objeto.getDataInicio() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataInicio()), "Data de início inválida!");
    }

}
