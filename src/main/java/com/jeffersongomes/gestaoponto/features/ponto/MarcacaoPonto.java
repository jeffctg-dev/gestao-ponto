package com.jeffersongomes.gestaoponto.features.ponto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class MarcacaoPonto {

    private Long id;
    private String idPonto;
    private LocalDateTime dataHora;

    public MarcacaoPonto(Long id, String idPonto, LocalDateTime dataHora) {
        this.id = id;
        this.idPonto = idPonto;
        this.dataHora = dataHora;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getIdPonto() {
        return idPonto;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public LocalTime getHora() {
        return dataHora.toLocalTime();
    }

    @Override
    public String toString() {
        return "MarcacaoPonto{" +
                "id=" + id +
                ", idPonto='" + idPonto + '\'' +
                ", dataHora=" + dataHora +
                '}';
    }

}
