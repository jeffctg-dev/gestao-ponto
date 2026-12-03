package com.jeffersongomes.gestaoponto.service;

import com.jeffersongomes.gestaoponto.dao.HorarioTrabalhoDAO;
import com.jeffersongomes.gestaoponto.exception.ValidationException;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class HorarioTrabalhoService {

    private final HorarioTrabalhoDAO horarioTrabalhoDAO;

    public HorarioTrabalhoService(
            HorarioTrabalhoDAO horarioTrabalhoDAO) {
        this.horarioTrabalhoDAO = Objects.requireNonNull(horarioTrabalhoDAO);
    }

    public void salvarHorarios(
            Long funcionarioId,
            List<HorarioTrabalho> horarios) {

        Objects.requireNonNull(funcionarioId);

        if (horarios == null || horarios.isEmpty()) {
            throw new ValidationException(
                    "Informe pelo menos um horário de trabalho."
            );
        }

        for (HorarioTrabalho horario : horarios) {

            if (horario == null) {
                throw new ValidationException("Horário inválido.");
            }

            validarPeriodos(horario.getPeriodos());
        }

        horarioTrabalhoDAO.saveAll(funcionarioId, horarios);
    }

    public List<HorarioTrabalho> buscarPorFuncionario(Long funcionarioId) {

        Objects.requireNonNull(funcionarioId);

        return horarioTrabalhoDAO.findAllByFuncionario(funcionarioId);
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