package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.VinculoCargo;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

public class VinculoCargoValidator extends Validator<VinculoCargo> {

    @Override
    public void validar(VinculoCargo objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getRegimeContratacao() == null, "Regime de contratação obrigatório!");
        check(objeto.getDataEntrada() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataEntrada()), "Data de entrada inválida!");
    }

}
