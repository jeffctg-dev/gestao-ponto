package com.jeffersongomes.gestaoponto.shared.ui.validation;

import com.jeffersongomes.gestaoponto.features.calendario.DataEspecial;

public class DataEspecialFormValidator extends FormValidator {

    private final String data;
    private final String descricao;
    private final DataEspecial.DataEspecialTipo tipo;
    private final boolean repetirAnualmente;

    public DataEspecialFormValidator(String data, String descricao, DataEspecial.DataEspecialTipo tipo, boolean repetirAnualmente) {
        this.data = data;
        this.descricao = descricao;
        this.tipo = tipo;
        this.repetirAnualmente = repetirAnualmente;
    }

    public boolean isValid() {
        if (isNull(tipo)) { errorMessage = "Selecione o tipo de data especial."; return false; }
        if (isNullOrEmpty(data)) { errorMessage = "Preencha a data."; return false; }
        if (isValidDate(data)) { errorMessage = "Preencha uma data válida."; return  false; }
        if (isNullOrEmpty(descricao)) { errorMessage = "Informe uma descrição para a data especial."; return false; }
        if (isNull(repetirAnualmente)) { errorMessage = "Informe se a data especial repete anualmente ou não."; return false; }
        return true;
    }

}
