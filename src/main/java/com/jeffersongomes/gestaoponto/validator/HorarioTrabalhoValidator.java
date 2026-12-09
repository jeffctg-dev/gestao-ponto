package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;

public class HorarioTrabalhoValidator extends Validator<HorarioTrabalho> {

    @Override
    public void validar(HorarioTrabalho objeto) {
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
        check(objeto.getDiaSemana() ==  null, "Dia da semana é obrigatório!");
    }

}