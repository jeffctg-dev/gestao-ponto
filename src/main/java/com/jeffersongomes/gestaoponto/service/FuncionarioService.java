package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.FuncionarioDAO;
import com.jeffersongomes.gestaoponto.dto.FuncionarioFechamentoDTO;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FuncionarioService extends BaseService<Funcionario> {

    private final FuncionarioDAO funcionarioDAO;

    public FuncionarioService(
            FuncionarioDAO dao,
            Validator<Funcionario> validator) {

        super(dao, validator);
        this.funcionarioDAO = dao;
    }

    public Map<String, Long> buscarTodosFuncionariosIdsPorPontoIds() {

        Map<String, Long> funcionariosIdsPorPontoIds = new HashMap<>();

        for (Funcionario funcionario : buscarTodos()) {

            funcionariosIdsPorPontoIds.put(
                    funcionario.getIdPonto(),
                    funcionario.getId()
            );
        }
        return funcionariosIdsPorPontoIds;
    }

    public List<FuncionarioFechamentoDTO> buscarTodosPorPeriodo(YearMonth periodo) {
        return funcionarioDAO.findAllByPeriodo(periodo);
    }

}