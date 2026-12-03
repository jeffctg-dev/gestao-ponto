package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.Funcao;

public class FuncaoValidator extends Validator<Funcao> {

    @Override
    public void validar(Funcao objeto) {
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
    }
}