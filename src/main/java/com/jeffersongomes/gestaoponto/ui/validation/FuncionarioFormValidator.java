package com.jeffersongomes.gestaoponto.ui.validation;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;

import java.time.LocalDate;

public class FuncionarioFormValidator extends FormValidator {

    private final String cpf;
    private final String nome;
    private final String dataNascimento;
    private final String matricula;
    private final String dataAdmissao;
    private final RegimeTrabalho regimeTrabalho;
    private final Long cargoId;

    public FuncionarioFormValidator(String cpf, String nome, String dataNascimento, String matricula, String dataAdmissao, RegimeTrabalho regimeTrabalho, Long cargoId) {
        this.cpf = cpf;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.matricula = matricula;
        this.dataAdmissao = dataAdmissao;
        this.regimeTrabalho = regimeTrabalho;
        this.cargoId = cargoId;
    }

    @Override
    public boolean isValid() {
        if (isEmpty(cpf)) { errorMessage = "Preencha o CPF."; return false; }
        if (isEmpty(nome)) { errorMessage = "Preencha o nome."; return false; }
        if (isEmpty(dataNascimento)) { errorMessage = "Preencha a data de nascimento."; return false; }
        if (isValidDate(dataNascimento)) { errorMessage = "Preencha uma data de nascimento válida."; return  false; }
        if (isEmpty(matricula)) { errorMessage = "Preencha a matrícula."; return  false; }
        if (isEmpty(dataAdmissao)) { errorMessage = "Preencha a data de admissão."; return  false; }
        if (isValidDate(dataAdmissao)) { errorMessage = "Preencha uma data de admissão válida."; return  false; }
        if (isNull(regimeTrabalho)) { errorMessage = "Selecione um regime."; return  false; }
        if (isNull(cargoId)) { errorMessage = "Selecione um cargo."; return  false; }
        return true;
    }

}
