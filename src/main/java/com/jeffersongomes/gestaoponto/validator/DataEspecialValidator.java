package com.jeffersongomes.gestaoponto.validator;

import com.jeffersongomes.gestaoponto.model.DataEspecial;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

public class DataEspecialValidator extends Validator<DataEspecial> {
    @Override
    public void validar(DataEspecial objeto) {
        check(objeto.getData() == null || !DateTimeUtils.isNotFutureDate(objeto.getData()), "Data inválida!");
        check(objeto.getTipo() == null, "Tipo obrigatório!");
        check(objeto.getDescricao() == null || objeto.getDescricao().isBlank(), "Descrição obrigatória!");
    }
}
