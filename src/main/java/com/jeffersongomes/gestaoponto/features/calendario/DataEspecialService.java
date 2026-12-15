package com.jeffersongomes.gestaoponto.features.calendario;

import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class DataEspecialService extends BaseService<DataEspecial> {
    public DataEspecialService(AbstractDAO<DataEspecial> dao, Validator<DataEspecial> validator) {
        super(dao, validator);
    }


}
