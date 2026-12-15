package com.jeffersongomes.gestaoponto.shared.ui.validation;

import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public abstract class FormValidator {

    protected String errorMessage;

    public abstract boolean isValid();

    public String getErrorMessage() {
        return errorMessage;
    }

    protected boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    protected boolean isNull(Object value) {
        return value == null;
    }

    /**
     * Verifica se uma String representa uma data válida e não anterior a 01/01/1900
     */
    protected boolean isValidDate(String dateStr) {
        if (isNullOrEmpty(dateStr)) {
            return false;
        }

        try {
            LocalDate date = LocalDate.parse(dateStr, DateTimeUtils.DATE_FORMATTER);
            LocalDate minDate = LocalDate.of(1900, 1, 1);
            return !date.isBefore(minDate);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Verifica se a data não é futura
     */
    protected boolean isNotFutureDate(String dateStr) {
        if (isNullOrEmpty(dateStr)) return false;

        try {
            LocalDate date = LocalDate.parse(dateStr, DateTimeUtils.DATE_FORMATTER);
            return !date.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

}
