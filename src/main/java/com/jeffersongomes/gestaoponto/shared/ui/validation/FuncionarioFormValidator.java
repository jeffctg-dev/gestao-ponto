package com.jeffersongomes.gestaoponto.shared.ui.validation;

public class FuncionarioFormValidator extends FormValidator {

    private final String cpf;
    private final String nome;
    private final String dataNascimento;
    private final String idPonto;

    public FuncionarioFormValidator(String cpf, String nome, String dataNascimento, String idPonto) {
        this.cpf = cpf;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.idPonto = idPonto;
    }

    @Override
    public boolean isValid() {
        if (isNullOrEmpty(cpf)) { errorMessage = "Preencha o CPF."; return false; }
        if (isNullOrEmpty(nome)) { errorMessage = "Preencha o nome."; return false; }
        if (isNullOrEmpty(dataNascimento)) { errorMessage = "Preencha a data de nascimento."; return false; }
        if (isValidDate(dataNascimento)) { errorMessage = "Preencha uma data de nascimento válida."; return  false; }
        if (isNullOrEmpty(idPonto)) { errorMessage = "ID de ponto inválido. Verifique o CPF"; return false; }
        return true;
    }

}
