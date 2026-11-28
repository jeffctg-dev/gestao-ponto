package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.Funcao;

public class FuncaoValidator extends Validator<Funcao> {

    @Override
    public void validar(Funcao f) {
        check(f.getNome() == null || f.getNome().isBlank(), "Nome obrigatório!");
    }
}