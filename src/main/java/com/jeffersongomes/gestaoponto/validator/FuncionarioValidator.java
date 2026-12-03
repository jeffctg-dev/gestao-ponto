package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class FuncionarioValidator extends Validator<Funcionario> {

    @Override
    public void validar(Funcionario objeto) {
        CPFValidator.validar(objeto.getCpf());
        check(objeto.getCpf() == null || objeto.getCpf().isBlank(), "O CPF é obrigatório!");
        check(objeto.getNome() == null || objeto.getNome().isBlank(), "Nome obrigatório!");
        check(objeto.getDataNascimento() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataNascimento()), "Data de nascimento inválida!");
        check(objeto.getMatricula() == null || objeto.getMatricula().isBlank(), "Matrícula obrigatória!");
        check(objeto.getDataAdmissao() == null || !DateTimeUtils.isNotFutureDate(objeto.getDataAdmissao()), "Data de admissão inválida!");
        check(!DateTimeUtils.isAfterOrEqual(objeto.getDataAdmissao(), objeto.getDataNascimento()), "Data de admissão deve ser posterior à data de nascimento!");
        check(objeto.getRegimeTrabalho() == null, "Regime de trabalho obrigatório!");
        check(objeto.getCargoId() == null, "Cargo obrigatório!");
    }
}