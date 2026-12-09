package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.VinculoFuncao;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

public class VinculoFuncaoValidator extends Validator<VinculoFuncao> {

    @Override
    public void validar(VinculoFuncao objeto) {
        check(objeto.getVinculoCargoId() ==  null, "Cargo é obrigatório!");
        check(objeto.getFuncaoId() ==  null, "Função é obrigatória!");
        check(objeto.getDataInicio() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataInicio()), "Data de início inválida!");
    }

}
