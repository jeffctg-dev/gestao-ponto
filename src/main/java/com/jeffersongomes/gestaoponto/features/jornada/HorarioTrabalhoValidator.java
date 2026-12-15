package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class HorarioTrabalhoValidator extends Validator<HorarioTrabalho> {

    // TODO revisar
    @Override
    public void validar(HorarioTrabalho objeto) {
        check(objeto.getJornadaTrabalhoId() ==  null, "Jornada de trabalho é obrigatória!");
//        check(objeto.getDiaSemana() ==  null, "Dia da semana é obrigatório!");
    }

}