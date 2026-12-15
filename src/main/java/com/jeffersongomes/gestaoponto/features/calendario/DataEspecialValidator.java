package com.jeffersongomes.gestaoponto.features.calendario;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class DataEspecialValidator extends Validator<DataEspecial> {
    @Override
    public void validar(DataEspecial objeto) {
        check(objeto.getData() == null || !DateTimeUtils.isNotFutureDate(objeto.getData()), "Data inválida!");
        check(objeto.getTipo() == null, "Tipo obrigatório!");
        check(objeto.getDescricao() == null || objeto.getDescricao().isBlank(), "Descrição obrigatória!");
    }
}
