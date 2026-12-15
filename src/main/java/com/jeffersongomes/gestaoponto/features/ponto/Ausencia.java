package com.jeffersongomes.gestaoponto.features.ponto;

import java.time.LocalDate;
import java.util.Objects;

public class Ausencia {

    public enum AusenciaTipo {
        ABONO,
        FERIAS,
        LICENCA
    }

    private Long id;
    private AusenciaTipo tipo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Long funcionarioId;

    public Ausencia(Long id, AusenciaTipo tipo, LocalDate dataInicio, LocalDate dataFim, Long funcionarioId) {
        this.id = id;
        this.tipo = tipo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.funcionarioId = funcionarioId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AusenciaTipo getTipo() {
        return tipo;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public Long getFuncionarioId() {
        return funcionarioId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ausencia that = (Ausencia) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Ausencia{" +
                "id=" + id +
                ", tipo=" + tipo +
                ", dataInicio=" + dataInicio +
                ", dataFim=" + dataFim +
                ", funcionarioId=" + funcionarioId +
                '}';
    }

}
