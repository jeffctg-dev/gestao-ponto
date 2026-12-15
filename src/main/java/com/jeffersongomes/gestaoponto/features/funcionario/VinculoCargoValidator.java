package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class VinculoCargoValidator extends Validator<VinculoCargo> {

    @Override
    public void validar(VinculoCargo objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getRegimeContratacao() == null, "Regime de contratação obrigatório!");
        check(objeto.getDataEntrada() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataEntrada()), "Data de entrada inválida!");
    }

}
