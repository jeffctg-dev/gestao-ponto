package com.jeffersongomes.gestaoponto.shared.validation;

import com.jeffersongomes.gestaoponto.shared.exception.ValidationException;

public final class CPFValidator {

    private CPFValidator() {
    }

    public static void validar(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new ValidationException("O CPF é obrigatório.");
        }

        // Remove caracteres não numéricos
        cpf = cpf.replaceAll("\\D", "");

        // Verifica tamanho e padrões inválidos
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            throw new ValidationException("CPF inválido: " + cpf);
        }

        try {
            // Cálculo do primeiro dígito verificador
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += (cpf.charAt(i) - '0') * (10 - i);
            }
            int primeiroDigito = 11 - (soma % 11);
            if (primeiroDigito >= 10) {
                primeiroDigito = 0;
            }

            // Cálculo do segundo dígito verificador
            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += (cpf.charAt(i) - '0') * (11 - i);
            }
            int segundoDigito = 11 - (soma % 11);
            if (segundoDigito >= 10) {
                segundoDigito = 0;
            }

            // Verifica se os dígitos calculados coincidem com os informados
            boolean valido = cpf.charAt(9) - '0' == primeiroDigito &&
                    cpf.charAt(10) - '0' == segundoDigito;

            if (!valido) {
                throw new ValidationException("CPF inválido: " + cpf);
            }

        } catch (NumberFormatException e) {
            throw new ValidationException("CPF contém caracteres inválidos.");
        }
    }
}
