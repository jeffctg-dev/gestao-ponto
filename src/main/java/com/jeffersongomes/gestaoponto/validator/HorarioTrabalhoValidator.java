package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;

public class HorarioTrabalhoValidator extends Validator<HorarioTrabalho> {

    // TODO revisar
    @Override
    public void validar(HorarioTrabalho objeto) {
        check(objeto.getJornadaTrabalhoId() ==  null, "Jornada de trabalho é obrigatória!");
//        check(objeto.getDiaSemana() ==  null, "Dia da semana é obrigatório!");
    }

}