package com.jeffersongomes.gestaoponto.model;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;

import java.time.LocalDate;

public class VinculoCargo {

    private Long id;
    private Long funcionarioId;
    private String matricula;
    RegimeTrabalho regime;
    private Long cargoId;
    private LocalDate dataEntrada;
    private LocalDate dataSaida;

    public VinculoCargo(Long id, Long funcionarioId, String matricula, RegimeTrabalho regime, Long cargoId, LocalDate dataEntrada, LocalDate dataSaida) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.matricula = matricula;
        this.regime = regime;
        this.cargoId = cargoId;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public Long getFuncionarioId() {
        return funcionarioId;
    }

    public String getMatricula() {
        return matricula;
    }

    public RegimeTrabalho getRegime() {
        return regime;
    }

    public Long getCargoId() {
        return cargoId;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    @Override
    public String toString() {
        return "VinculoCargo{" +
                "id=" + id +
                ", funcionarioId=" + funcionarioId +
                ", matricula='" + matricula + '\'' +
                ", regime=" + regime +
                ", cargoId=" + cargoId +
                ", dataEntrada=" + dataEntrada +
                ", dataSaida=" + dataSaida +
                '}';
    }

}
