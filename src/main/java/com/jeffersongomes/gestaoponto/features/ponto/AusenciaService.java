package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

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
