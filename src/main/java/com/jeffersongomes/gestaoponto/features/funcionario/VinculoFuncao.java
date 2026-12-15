package com.jeffersongomes.gestaoponto.features.funcionario;

import java.time.LocalDate;

public class VinculoFuncao {

    private Long id;
    private Long vinculoCargoId;
    private Long funcaoId;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    public VinculoFuncao(Long id, Long vinculoCargoId, Long funcaoId, LocalDate dataInicio, LocalDate dataFim) {
        this.id = id;
        this.vinculoCargoId = vinculoCargoId;
        this.funcaoId = funcaoId;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVinculoCargoId() {
        return vinculoCargoId;
    }

    public void setVinculoCargoId(Long vinculoCargoId) {
        this.vinculoCargoId = vinculoCargoId;
    }

    public Long getFuncaoId() {
        return funcaoId;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    @Override
    public String toString() {
        return "VinculoFuncao{" +
                "id=" + id +
                ", vinculoCargoId=" + vinculoCargoId +
                ", funcaoId=" + funcaoId +
                ", dataInicio=" + dataInicio +
                ", dataFim=" + dataFim +
                '}';
    }

}
