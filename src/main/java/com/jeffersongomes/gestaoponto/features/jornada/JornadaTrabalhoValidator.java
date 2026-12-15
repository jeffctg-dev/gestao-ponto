package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class JornadaTrabalhoValidator extends Validator<JornadaTrabalho> {

    // TODO revisar para incluir duracao do ciclo
    @Override
    public void validar(JornadaTrabalho objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getDataInicio() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataInicio()), "Data de início inválida!");


    }

}