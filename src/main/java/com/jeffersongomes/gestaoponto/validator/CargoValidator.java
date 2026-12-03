package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.Cargo;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

public class CargoValidator extends Validator<Cargo> {

    @Override
    public void validar(Cargo objeto) {
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
    }
}