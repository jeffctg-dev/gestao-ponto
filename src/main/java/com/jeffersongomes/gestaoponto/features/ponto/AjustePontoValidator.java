package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class AjustePontoValidator extends Validator<AjustePonto> {

    @Override
    public void validar(AjustePonto objeto) {
        check(objeto.getData() == null, "Data obrigatória!");
        if (objeto.getOperacao().equals(AjustePonto.Operacao.INCLUSAO)) {
            check(objeto.getHora() == null, "Hora obrigatória!");
        }
        if (objeto.getOperacao().equals(AjustePonto.Operacao.DESCONSIDERACAO)) {
            check(objeto.getMarcacaoPontoId() == null, "Marcação obrigatória!");
        }
        check(objeto.getJustificativa() == null || objeto.getJustificativa().isBlank(), "Justificativa obrigatória!");
        check(objeto.getFuncionarioId() ==  null, "Funcionário é obrigatório!");
    }

}
