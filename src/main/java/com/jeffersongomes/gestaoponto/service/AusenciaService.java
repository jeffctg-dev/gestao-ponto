package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.AusenciaDAO;
import com.jeffersongomes.gestaoponto.model.Ausencia;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.time.YearMonth;
import java.util.List;

public class AusenciaService extends BaseService {

    private final AusenciaDAO ausenciaDAO;

    public AusenciaService(
            AusenciaDAO dao,
            Validator<Ausencia> validator) {

        super(dao, validator);
        this.ausenciaDAO = dao;
    }

    public List<Ausencia> buscarPorFuncionario(Long funcionarioId) {
        return ausenciaDAO.findAllByFuncionario(funcionarioId);
    }

    public List<Ausencia> buscarPorFuncionarioEPeriodo(Long funcionarioId, YearMonth periodo) {
        return ausenciaDAO.findAllByFuncionarioAndPeriodo(funcionarioId, periodo);
    }

}
