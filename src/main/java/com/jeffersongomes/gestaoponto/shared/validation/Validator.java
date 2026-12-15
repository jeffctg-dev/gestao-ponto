package com.jeffersongomes.gestaoponto.shared.validation;

import com.jeffersongomes.gestaoponto.shared.exception.ValidationException;

public abstract class Validator<T> {

    public abstract void validar(T objeto);

    protected void check(boolean condition, String message) {
        if (condition) {
            throw new ValidationException(message);
        }
    }
}
