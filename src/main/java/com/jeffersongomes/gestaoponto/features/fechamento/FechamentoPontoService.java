package com.jeffersongomes.gestaoponto.features.fechamento;

import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.features.folha.FolhaPontoService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class FechamentoPontoService extends BaseService<FechamentoPonto> {

    private final FolhaPontoService service;

    public FechamentoPontoService(AbstractDAO<FechamentoPonto> dao, Validator<FechamentoPonto> validator, FolhaPontoService service) {
        super(dao, validator);
        this.service = service;
    }
}
