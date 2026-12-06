package com.jeffersongomes.gestaoponto.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class AjustePonto {

    private Long id;
    private LocalDate data;
    private LocalTime hora;
    private Operacao operacao;
    private String justificativa;
    private Long funcionarioId;
    private Long marcacaoPontoId;

    public AjustePonto(Long id, LocalDate data, LocalTime hora, Operacao operacao, String justificativa, Long funcionarioId, Long marcacaoPontoId) {
        this.id = id;
        this.data = data;
        this.hora = hora;
        this.operacao = operacao;
        this.justificativa = justificativa;
        this.funcionarioId = funcionarioId;
        this.marcacaoPontoId = marcacaoPontoId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public Operacao getOperacao() {
        return operacao;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public Long getFuncionarioId() {
        return funcionarioId;
    }

    public Long getMarcacaoPontoId() {
        return marcacaoPontoId;
    }

    public LocalDate getD() {
        return null;
    }

    public enum Operacao {
        INCLUSAO,
        DESCONSIDERACAO
    }

    @Override
    public String toString() {
        return "AjustePonto{" +
                "id=" + id +
                ", data=" + data +
                ", hora=" + hora +
                ", operacao=" + operacao +
                ", justificativa='" + justificativa + '\'' +
                ", funcionarioId=" + funcionarioId +
                ", marcacaoPontoId=" + marcacaoPontoId +
                '}';
    }

}
