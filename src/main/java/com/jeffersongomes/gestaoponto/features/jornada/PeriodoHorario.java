package com.jeffersongomes.gestaoponto.features.jornada;

import java.time.LocalTime;

public class PeriodoHorario {

    private Long id;
    private Long horarioTrabalhoId;
    private Integer ordem;
    private LocalTime entrada;
    private LocalTime saida;

    public PeriodoHorario(Long id, Long horarioTrabalhoId, Integer ordem, LocalTime entrada, LocalTime saida) {
        this.id = id;
        this.horarioTrabalhoId = horarioTrabalhoId;
        this.ordem = ordem;
        this.entrada = entrada;
        this.saida = saida;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setHorarioTrabalhoId(Long horarioTrabalhoId) {
        this.horarioTrabalhoId = horarioTrabalhoId;
    }

    public Long getHorarioTrabalhoId() {
        return horarioTrabalhoId;
    }

    public Integer getOrdem() {
        return ordem;
    }

    public void setOrdem(Integer ordem) {
        this.ordem = ordem;
    }

    public LocalTime getEntrada() {
        return entrada;
    }

    public void setEntrada(LocalTime entrada) {
        this.entrada = entrada;
    }

    public LocalTime getSaida() {
        return saida;
    }

    public void setSaida(LocalTime saida) {
        this.saida = saida;
    }

    @Override
    public String toString() {
        return "PeriodoHorario{" +
                "id=" + id +
                ", horarioTrabalhoId=" + horarioTrabalhoId +
                ", ordem=" + ordem +
                ", entrada=" + entrada +
                ", saida=" + saida +
                '}';
    }

}
