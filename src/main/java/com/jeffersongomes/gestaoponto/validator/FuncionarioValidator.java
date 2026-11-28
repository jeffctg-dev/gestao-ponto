package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class FuncionarioValidator extends Validator<Funcionario> {

    @Override
    public void validar(Funcionario f) {
        CPFValidator.validar(f.getCpf());
        check(f.getCpf() == null || f.getCpf().isBlank(), "O CPF é obrigatório!");
        check(f.getNome() == null || f.getNome().isBlank(), "Nome obrigatório!");
        check(f.getDataNascimento() == null || !DateTimeUtils.isNotFutureDate(f.getDataNascimento()), "Data de nascimento inválida!");
        check(f.getMatricula() == null || f.getMatricula().isBlank(), "Matrícula obrigatória!");
        check(f.getDataAdmissao() == null || !DateTimeUtils.isNotFutureDate(f.getDataAdmissao()), "Data de admissão inválida!");
        check(!DateTimeUtils.isAfterOrEqual(f.getDataAdmissao(), f.getDataNascimento()), "Data de admissão deve ser posterior à data de nascimento!");
        check(f.getRegimeTrabalho() == null, "Regime de trabalho obrigatório!");
        check(f.getCargoId() == null, "Cargo obrigatório!");
    }
}