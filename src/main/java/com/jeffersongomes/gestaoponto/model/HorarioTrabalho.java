package com.jeffersongomes.gestaoponto.model;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

public class HorarioTrabalho {

    private Long id;
    private Long jornadaTrabalhoId;
    private DayOfWeek diaSemana;
    private Integer diaCiclo;
    private List<PeriodoHorario> periodos;

    public HorarioTrabalho(Long id, Long jornadaTrabalhoId, DayOfWeek diaSemana, Integer diaCiclo, List<PeriodoHorario> periodos) {
        this.id = id;
        this.jornadaTrabalhoId = jornadaTrabalhoId;
        this.diaSemana = diaSemana;
        this.diaCiclo = diaCiclo;
        this.periodos = periodos;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJornadaTrabalhoId() {
        return jornadaTrabalhoId;
    }

    public void setJornadaTrabalhoId(Long jornadaTrabalhoId) {
        this.jornadaTrabalhoId = jornadaTrabalhoId;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public Integer getDiaCiclo() {
        return diaCiclo;
    }

    public List<PeriodoHorario> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<PeriodoHorario> periodos) {
        this.periodos = periodos;
    }

    @Override
    public String toString() {
        return "HorarioTrabalho{" +
                "id=" + id +
                ", jornadaTrabalhoId=" + jornadaTrabalhoId +
                ", diaSemana=" + diaSemana +
                ", diaCiclo=" + diaCiclo +
                ", periodos=" + periodos +
                '}';
    }

}

