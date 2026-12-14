package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.HorarioTrabalhoDAO;
import com.jeffersongomes.gestaoponto.exception.ValidationException;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;
import com.jeffersongomes.gestaoponto.validator.Validator;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class HorarioTrabalhoService {

    private final HorarioTrabalhoDAO dao;
    private final Validator<HorarioTrabalho> validator;

    public HorarioTrabalhoService(HorarioTrabalhoDAO dao, Validator<HorarioTrabalho> validator) {
        this.dao = Objects.requireNonNull(dao);
        this.validator = validator;
    }

    public void salvarHorarios(
            Long funcionarioId,
            List<HorarioTrabalho> horarios) {

//        Objects.requireNonNull(funcionarioId);
//
//        if (horarios == null || horarios.isEmpty()) {
//            throw new ValidationException(
//                    "Informe pelo menos um horário de trabalho."
//            );
//        }
//
//        for (HorarioTrabalho horario : horarios) {
//
//            if (horario == null) {
//                throw new ValidationException("Horário inválido.");
//            }
//
//            validarPeriodos(horario.getPeriodos());
//        }
//
//        dao.saveAll(funcionarioId, horarios);
    }

    public List<HorarioTrabalho> buscarPorFuncionario(Long funcionarioId) {

        Objects.requireNonNull(funcionarioId);

//        return dao.findAllByJornada(funcionarioId);
        return null;
    }

    private void validarPeriodos(List<PeriodoHorario> periodos) {

        if (periodos == null || periodos.isEmpty()) {
            throw new ValidationException(
                    "Informe pelo menos um período de trabalho."
            );
        }

        LocalTime ultimaSaida = null;

        for (PeriodoHorario periodo : periodos) {

            if (periodo == null) {
                throw new ValidationException("Horário inválido.");
            }

            LocalTime entrada = periodo.getEntrada();
            LocalTime saida = periodo.getSaida();

            if (entrada == null || saida == null) {
                throw new ValidationException(
                        "Todos os horários devem ser informados."
                );
            }

            if (!saida.isAfter(entrada)) {
                throw new ValidationException(
                        "A saída deve ser posterior à entrada."
                );
            }

            if (ultimaSaida != null && !entrada.isAfter(ultimaSaida)) {
                throw new ValidationException(
                        "Os períodos não podem se sobrepor."
                );
            }

            ultimaSaida = saida;
        }
    }

}