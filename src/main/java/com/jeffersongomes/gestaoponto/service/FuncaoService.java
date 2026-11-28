package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.FuncaoDAO;
import com.jeffersongomes.gestaoponto.model.Funcao;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class FuncaoService extends BaseService<Funcao> {

    public FuncaoService(
            FuncaoDAO dao,
            Validator<Funcao> validator) {

        super(dao, validator);
    }

}