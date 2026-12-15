package com.jeffersongomes.gestaoponto.shared.util;

import com.jeffersongomes.gestaoponto.shared.validation.CPFValidator;

public final class IdPontoGenerator {

    private IdPontoGenerator() {
    }

    /** Método usado pelo listener na UI. Não lança exceção. */
    public static String gerarIdPontoOptional(String cpf) {
        if (cpf == null) return null;

        String numeros = cpf.replaceAll("\\D", "");
        if (numeros.length() < 11) return null;

        String id = numeros.substring(0, 9);
        return id.replaceFirst("^0+", "");
    }

    public static String gerarIdPonto(String cpf) {
        CPFValidator.validar(cpf);

        // Remove tudo que não for dígito
        String numeros = cpf.replaceAll("\\D", "");


        // Extrai os 9 primeiros dígitos
        String id = numeros.substring(0, 9);

        // Remove zeros à esquerda
        return id.replaceFirst("^0+", "");
    }

}
