package com.jeffersongomes.gestaoponto.features.fechamento;

import java.time.LocalDate;

public class FechamentoPonto {

    private Long id;
    private Long folhaPontoId;
    private LocalDate dataFechamento;

    public FechamentoPonto(Long id, Long folhaPontoId, LocalDate dataFechamento) {
        this.id = id;
        this.folhaPontoId = folhaPontoId;
        this.dataFechamento = dataFechamento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFolhaPontoId() {
        return folhaPontoId;
    }

    public LocalDate getDataFechamento() {
        return dataFechamento;
    }

    @Override
    public String toString() {
        return "FechamentoPonto{" +
                "id=" + id +
                ", folhaPontoId=" + folhaPontoId +
                ", dataFechamento=" + dataFechamento +
                '}';
    }

}
