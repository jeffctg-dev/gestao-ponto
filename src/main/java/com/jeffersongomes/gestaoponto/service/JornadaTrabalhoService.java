package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.JornadaTrabalhoDAO;
import com.jeffersongomes.gestaoponto.model.JornadaTrabalho;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class JornadaTrabalhoService extends BaseService<JornadaTrabalho> {

    private final JornadaTrabalhoDAO jornadaTrabalhoDAO;

    public JornadaTrabalhoService(
            JornadaTrabalhoDAO dao,
            Validator<JornadaTrabalho> validator) {

        super(dao, validator);
        this.jornadaTrabalhoDAO = dao;
    }

    public void salvarTodos(JornadaTrabalho jornadaTrabalho) {
        jornadaTrabalhoDAO.saveAll(jornadaTrabalho);
    }

    public List<JornadaTrabalho> buscarPorFuncionario(Long funcionarioId) {

        Objects.requireNonNull(funcionarioId);

        return jornadaTrabalhoDAO.findAllByFuncionario(funcionarioId);
    }

    public List<JornadaTrabalho> buscarPorFuncionarioEPeriodo(Long funcionarioId, YearMonth periodo) {
        return jornadaTrabalhoDAO.findAllByFuncionarioAndPeriodo(funcionarioId, periodo);
    }

}
