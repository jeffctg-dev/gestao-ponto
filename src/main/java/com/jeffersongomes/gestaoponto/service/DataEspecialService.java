package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.AbstractDAO;
import com.jeffersongomes.gestaoponto.model.DataEspecial;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class DataEspecialService extends BaseService<DataEspecial> {
    public DataEspecialService(AbstractDAO<DataEspecial> dao, Validator<DataEspecial> validator) {
        super(dao, validator);
    }


}
