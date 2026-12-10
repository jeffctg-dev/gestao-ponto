package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

public class JornadaTrabalhoValidator extends Validator<JornadaTrabalho> {

    // TODO revisar para incluir duracao do ciclo
    @Override
    public void validar(JornadaTrabalho objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getDataInicio() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataInicio()), "Data de início inválida!");


    }

}