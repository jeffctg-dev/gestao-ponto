package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.VinculoFuncaoDAO;
import com.jeffersongomes.gestaoponto.model.VinculoCargo;
import com.jeffersongomes.gestaoponto.model.VinculoFuncao;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.util.List;
import java.util.Objects;

public class VinculoFuncaoService extends BaseService<VinculoFuncao> {

    private final VinculoFuncaoDAO vinculoFuncaoDAO;

    public VinculoFuncaoService(
            VinculoFuncaoDAO dao,
            Validator<VinculoFuncao> validator) {

        super(dao, validator);
        this.vinculoFuncaoDAO = dao;
    }

    public List<VinculoFuncao> buscarPorFuncionario(Long vinculoCargoId) {

        Objects.requireNonNull(vinculoCargoId);

        return vinculoFuncaoDAO.findAllByFuncionario(vinculoCargoId);
    }

    public void salvarTodos(List<VinculoFuncao> vinculos) {
        vinculos.forEach(vinculo -> {
            if (vinculo.getId() == null) {
                vinculo.setId(vinculoFuncaoDAO.insert(vinculo).getId());
            } else {
                vinculoFuncaoDAO.update(vinculo);
            }
        });
    }

}