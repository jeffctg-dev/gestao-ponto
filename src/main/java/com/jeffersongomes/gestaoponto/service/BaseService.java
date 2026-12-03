package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.AbstractDAO;
import com.jeffersongomes.gestaoponto.dao.HorarioTrabalhoDAO;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.util.List;
import java.util.Objects;

public abstract class BaseService<T> {

    protected final AbstractDAO<T> dao;
    protected final Validator<T> validator;

    protected BaseService(
            AbstractDAO<T> dao,
            Validator<T> validator) {

        this.dao = Objects.requireNonNull(dao);
        this.validator = Objects.requireNonNull(validator);
    }

    public T salvar(T entity) {

        validator.validar(entity);

        return dao.insert(entity);
    }


    public T buscarPorId(Long id) {

        Objects.requireNonNull(id, "ID não pode ser nulo.");

        return dao.findById(id);
    }


    public List<T> buscarTodos() {

        return dao.findAll();
    }


    public T atualizar(T entity) {

        validator.validar(entity);

        dao.update(entity);

        return entity;
    }


    public void remover(Long id) {

        Objects.requireNonNull(id, "ID não pode ser nulo.");

        dao.deleteById(id);
    }
}
