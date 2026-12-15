package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.CPFValidator;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class FuncionarioValidator extends Validator<Funcionario> {

    @Override
    public void validar(Funcionario objeto) {
        CPFValidator.validar(objeto.getCpf());
        check(objeto.getCpf() == null || objeto.getCpf().isBlank(), "O CPF é obrigatório!");
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
        check(objeto.getDataNascimento() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataNascimento()), "Data de nascimento inválida!");
    }
}