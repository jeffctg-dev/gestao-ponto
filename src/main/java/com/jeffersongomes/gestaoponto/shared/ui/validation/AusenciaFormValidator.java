package com.jeffersongomes.gestaoponto.shared.ui.validation;

import com.jeffersongomes.gestaoponto.features.ponto.Ausencia;

public class AusenciaFormValidator extends FormValidator {

    private final Ausencia.AusenciaTipo tipo;
    private final String dataInicio;
    private final String dataFim;

    public AusenciaFormValidator(Ausencia.AusenciaTipo tipo, String dataInicio, String dataFim) {
        this.tipo = tipo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public boolean isValid() {
        if (isNull(dataInicio)) { errorMessage = "Selecione a data de início."; return false; }
        if (isValidDate(dataInicio)) { errorMessage = "Data de início inválida."; return  false; }
        if (isNull(dataFim)) { errorMessage = "Selecione a data de fim."; return false; }
        if (isValidDate(dataFim)) { errorMessage = "Data de fim inválida."; return  false; }
        if (isNull(tipo)) { errorMessage = "Selecione o tipo de dia especial."; return  false; }
        return true;
    }

}
