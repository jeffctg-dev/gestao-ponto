package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.CargoDAO;
import com.jeffersongomes.gestaoponto.model.Cargo;
import com.jeffersongomes.gestaoponto.validator.Validator;

public class CargoService extends BaseService<Cargo> {

    public CargoService(
            CargoDAO dao,
            Validator<Cargo> validator) {

        super(dao, validator);
    }

}