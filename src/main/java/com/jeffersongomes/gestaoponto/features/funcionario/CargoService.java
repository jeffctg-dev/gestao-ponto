package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

public class CargoService extends BaseService<Cargo> {

    public CargoService(
            CargoDAO dao,
            Validator<Cargo> validator) {

        super(dao, validator);
    }

}