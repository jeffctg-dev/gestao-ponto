package com.jeffersongomes.gestaoponto.shared.ui.validation;

import com.jeffersongomes.gestaoponto.features.ponto.AjustePonto;

import java.time.LocalTime;

public class AjustePontoFormValidator extends FormValidator {

    private final AjustePonto.Operacao operacao;
    private final String data;
    private final LocalTime hora;
    private final LocalTime marcacao;
    private final String justificativa;
    private final String descricao;

    public AjustePontoFormValidator(AjustePonto.Operacao operacao, String data, LocalTime hora, LocalTime marcacao, String justificativa, String descricao) {
        this.operacao = operacao;
        this.data = data;
        this.hora = hora;
        this.marcacao = marcacao;
        this.justificativa = justificativa;
        this.descricao = descricao;
    }

    public boolean isValid() {
        if (isNull(operacao)) { errorMessage = "Selecione o tipo de operação."; return false; }
        if (isNull(data)) { errorMessage = "Selecione a data."; return false; }
        if (isValidDate(data)) { errorMessage = "Data inválida."; return  false; }
        if (operacao.equals(AjustePonto.Operacao.INCLUSAO) && isNull(hora)) { errorMessage = "Preencha uma hora."; return false; }
        if (operacao.equals(AjustePonto.Operacao.DESCONSIDERACAO) && isNull(marcacao)) { errorMessage = "Selecione uma marcação de ponto."; return false; }
        if (isNullOrEmpty(justificativa)) { errorMessage = "Selecione uma justificativa para o ajuste de ponto."; return false; }
        if (justificativa.equals("Outras") && isNullOrEmpty(descricao)) { errorMessage = "Preencha uma descrição para a justificativa."; return false; }
        return true;
    }

}
