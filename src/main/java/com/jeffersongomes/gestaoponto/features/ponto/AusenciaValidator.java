package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class AusenciaValidator extends Validator<Ausencia> {

    @Override
    public void validar(Ausencia objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getTipo() == null, "Tipo é obrigatório!");
        check(objeto.getDataInicio() == null, "Data de início obrigatória!");
        check(objeto.getDataFim() == null, "Data do fim obrigatória!");
        check(!DateTimeUtils.isAfterOrEqual(objeto.getDataFim(), objeto.getDataInicio()), "Data do fim deve ser posterior à data de início!");
    }

}
