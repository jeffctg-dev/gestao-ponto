package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.AbstractDAO;
import com.jeffersongomes.gestaoponto.model.FechamentoPonto;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class FechamentoPontoService extends BaseService<FechamentoPonto> {

    private final FolhaPontoService service;

    public FechamentoPontoService(AbstractDAO<FechamentoPonto> dao, Validator<FechamentoPonto> validator, FolhaPontoService service) {
        super(dao, validator);
        this.service = service;
    }
}
