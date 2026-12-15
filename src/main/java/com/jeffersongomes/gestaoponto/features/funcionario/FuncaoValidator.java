package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class FuncaoValidator extends Validator<Funcao> {

    @Override
    public void validar(Funcao objeto) {
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
    }
}