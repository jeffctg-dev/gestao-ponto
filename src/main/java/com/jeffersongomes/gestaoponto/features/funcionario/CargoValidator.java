package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class CargoValidator extends Validator<Cargo> {

    @Override
    public void validar(Cargo objeto) {
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
    }
}