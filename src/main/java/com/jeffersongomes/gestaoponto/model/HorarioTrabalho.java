package com.jeffersongomes.gestaoponto.model;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

public class HorarioTrabalho {

    private Long id;
    private DayOfWeek diaSemana;
    private Long funcionarioId;
    private List<PeriodoHorario> periodos = new ArrayList<>();

    public HorarioTrabalho(Long id, DayOfWeek diaSemana, Long funcionarioId, List<PeriodoHorario> periodos) {
        this.id = id;
        this.diaSemana = diaSemana;
        this.funcionarioId = funcionarioId;
        this.periodos = periodos;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public Long getFuncionarioId() {
        return funcionarioId;
    }

    public void setPeriodos(List<PeriodoHorario> periodos) {
        this.periodos = periodos;
    }

    public List<PeriodoHorario> getPeriodos() {
        return periodos;
    }

    @Override
    public String toString() {
        return "HorarioTrabalho{" +
                "id=" + id +
                ", diaSemana=" + diaSemana +
                ", funcionarioId=" + funcionarioId +
                ", periodos=" + periodos +
                '}';
    }

}

