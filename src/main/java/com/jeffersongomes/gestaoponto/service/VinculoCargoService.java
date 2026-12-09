package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.VinculoCargoDAO;
import com.jeffersongomes.gestaoponto.model.VinculoCargo;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.util.List;
import java.util.Objects;

public class VinculoCargoService extends BaseService<VinculoCargo> {

    private final VinculoCargoDAO vinculoCargoDAO;

    public VinculoCargoService(
            VinculoCargoDAO dao,
            Validator<VinculoCargo> validator) {

        super(dao, validator);
        this.vinculoCargoDAO = dao;
    }

    public List<VinculoCargo> buscarPorFuncionario(Long funcionarioId) {

        Objects.requireNonNull(funcionarioId);

        return vinculoCargoDAO.findAllByFuncionario(funcionarioId);
    }

//    public void salvarTodos(List<VinculoCargo> vinculos) {
//        vinculos.forEach(vinculo -> {
//            if (vinculo.getId() == null) {
//                salvar(vinculo);
//            } else {
//                atualizar(vinculo);
//            }
//        });
//    }

    public void salvarTodos(List<VinculoCargo> vinculos) {
        vinculos.forEach(vinculo -> {
            if (vinculo.getId() == null) {
                vinculo.setId(vinculoCargoDAO.insert(vinculo).getId());
            } else {
                vinculoCargoDAO.update(vinculo);
            }
        });
    }

//    public void salvarTodos(List<VinculoCargo> vinculos) {
//        vinculos.forEach(this::salvar);
//    }

    public void atualizarTodos(List<VinculoCargo> vinculos) {
        vinculos.forEach(this::atualizar);
    }

}