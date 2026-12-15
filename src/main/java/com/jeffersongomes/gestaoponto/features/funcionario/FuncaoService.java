package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class FuncaoService extends BaseService<Funcao> {

    public FuncaoService(
            FuncaoDAO dao,
            Validator<Funcao> validator) {

        super(dao, validator);
    }

}