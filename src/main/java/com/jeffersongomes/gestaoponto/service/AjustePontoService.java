package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.AjustePontoDAO;
import com.jeffersongomes.gestaoponto.model.AjustePonto;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.time.YearMonth;
import java.util.List;

// TODO: Impedir a exclusão de ajustes de ponto quando a folha de frequência do respectivo mês já estiver fechada.
public class AjustePontoService extends BaseService<AjustePonto> {

    private final AjustePontoDAO ajustePontoDAO;

    public AjustePontoService(
            AjustePontoDAO dao,
            Validator<AjustePonto> validator) {

        super(dao, validator);

        this.ajustePontoDAO = dao;
    }

    public List<AjustePonto> buscarPorFuncionario(Long funcionarioId) {
        return ajustePontoDAO.findAllByFuncionario(funcionarioId);
    }

    public List<AjustePonto> buscarPorFuncionarioECompetencia(Long funcionarioId, YearMonth competencia) {
        return ajustePontoDAO.findAllByFuncionarioAndCompetencia(funcionarioId, competencia);
    }


}