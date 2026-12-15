package com.jeffersongomes.gestaoponto.features.funcionario;

import java.time.LocalDate;
import java.util.List;

public class VinculoCargo {

    public enum RegimeContratacao {
        CONCURSADO_EFETIVO,
        CONTRATO_TEMPORARIO,
        CONTRATO_TERCEIRIZADO,
        CONTRATO_CLT
    }

    private Long id;
    private Long funcionarioId;
    private String matricula;
    RegimeContratacao regimeContratacao;
    private Long cargoId;
    private LocalDate dataEntrada;
    private LocalDate dataSaida;
    private List<VinculoFuncao> vinculosFuncao;

    public VinculoCargo(Long id, Long funcionarioId, String matricula, RegimeContratacao regimeContratacao, Long cargoId, LocalDate dataEntrada, LocalDate dataSaida, List<VinculoFuncao> vinculosFuncao) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.matricula = matricula;
        this.regimeContratacao = regimeContratacao;
        this.cargoId = cargoId;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.vinculosFuncao = vinculosFuncao;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setVinculosFuncao(List<VinculoFuncao> vinculosFuncao) {
        this.vinculosFuncao = vinculosFuncao;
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

    public RegimeContratacao getRegimeContratacao() {
        return regimeContratacao;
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

    public List<VinculoFuncao> getVinculosFuncao() {
        return vinculosFuncao;
    }

    @Override
    public String toString() {
        return "VinculoCargo{" +
                "id=" + id +
                ", funcionarioId=" + funcionarioId +
                ", matricula='" + matricula + '\'' +
                ", regimeContratacao=" + regimeContratacao +
                ", cargoId=" + cargoId +
                ", dataEntrada=" + dataEntrada +
                ", dataSaida=" + dataSaida +
                ", vinculosFuncao=" + vinculosFuncao +
                '}';
    }

}
