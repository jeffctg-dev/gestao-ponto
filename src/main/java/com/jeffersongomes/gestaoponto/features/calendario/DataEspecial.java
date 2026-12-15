package com.jeffersongomes.gestaoponto.features.calendario;

import java.time.LocalDate;
import java.util.Objects;

public class DataEspecial {

    public enum DataEspecialTipo {
        FERIADO,
        PONTO_FACULTATIVO
    }

    private Long id;
    private LocalDate data;
    private String descricao;
    private DataEspecialTipo tipo;
    private boolean repetirAnualmente;

    public DataEspecial(Long id, LocalDate data, String descricao, DataEspecialTipo tipo, boolean repetirAnualmente) {
        this.id = id;
        this.data = data;
        this.descricao = descricao;
        this.tipo = tipo;
        this.repetirAnualmente = repetirAnualmente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    public DataEspecialTipo getTipo() {
        return tipo;
    }

    public boolean isRepetirAnualmente() {
        return repetirAnualmente;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        DataEspecial that = (DataEspecial) object;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "DataEspecial{" +
                "id=" + id +
                ", data=" + data +
                ", descricao='" + descricao + '\'' +
                ", tipo=" + tipo +
                ", repetirAnualmente=" + repetirAnualmente +
                '}';
    }

}