package com.jeffersongomes.gestaoponto.features.jornada;

import java.time.LocalDate;
import java.util.List;

// TODO: Implementar suporte a escalas alternadas, utilizando
// quantidadeDiasCiclo e dataInicioCiclo para determinar
// a posição do ciclo em cada data. Atualmente, a jornada
// considera exclusivamente dias fixos da semana (diaSemana).
public class JornadaTrabalho {

    private Long id;
    private Long funcionarioId;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Integer quantidadeDiasCiclo;
    private LocalDate dataInicioCiclo;
    private List<HorarioTrabalho> horarios;

    public JornadaTrabalho(Long id, Long funcionarioId, LocalDate dataInicio, LocalDate dataFim, Integer quantidadeDiasCiclo, LocalDate dataInicioCiclo, List<HorarioTrabalho> horarios) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.quantidadeDiasCiclo = quantidadeDiasCiclo;
        this.dataInicioCiclo = dataInicioCiclo;
        this.horarios = horarios;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFuncionarioId() {
        return funcionarioId;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public Integer getQuantidadeDiasCiclo() {
        return quantidadeDiasCiclo;
    }

    public LocalDate getDataInicioCiclo() {
        return dataInicioCiclo;
    }

    public List<HorarioTrabalho> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioTrabalho> horarios) {
        this.horarios = horarios;
    }

    @Override
    public String toString() {
        return "JornadaTrabalho{" +
                "id=" + id +
                ", funcionarioId=" + funcionarioId +
                ", dataInicio=" + dataInicio +
                ", dataFim=" + dataFim +
                ", quantidadeDiasCiclo=" + quantidadeDiasCiclo +
                ", dataInicioCiclo=" + dataInicioCiclo +
                ", horarios=" + horarios +
                '}';
    }

}
