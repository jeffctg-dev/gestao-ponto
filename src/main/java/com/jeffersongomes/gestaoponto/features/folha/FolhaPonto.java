package com.jeffersongomes.gestaoponto.features.folha;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class FolhaPonto {

    public enum SituacaoDia {
        NORMAL,
        PENDENTE
    }

    private Long id;
    private Long funcionarioId;
    private String nomeFuncionario;
    private String nomeSocial;
    private String cargoAtual;
    private LocalDate dataEntradaCargo;
    private LocalDate dataSaidaCargo;
    private String funcaoAtual;
    private YearMonth competencia;
    private List<DiaFolhaPontoDTO> dadosDiarios;
    private int totalHorasPrevistas;
    private int totalHorasTrabalhadas;
    private int totalHorasExcedentes;
    private int totalHorasDevidas;
    private int totalHorasAbonadas;

    public FolhaPonto(
            Long id,
            Long funcionarioId,
            String nomeFuncionario,
            String nomeSocial,
            String cargoAtual,
            LocalDate dataEntradaCargo,
            LocalDate dataSaidaCargo,
            String funcaoAtual,
            YearMonth competencia,
            List<DiaFolhaPontoDTO> dadosDiarios,
            int totalHorasPrevistas,
            int totalHorasTrabalhadas,
            int totalHorasExcedentes,
            int totalHorasDevidas,
            int totalHorasAbonadas) {

        this.id = id;
        this.funcionarioId = Objects.requireNonNull(funcionarioId);
        this.nomeFuncionario = Objects.requireNonNull(nomeFuncionario);
        this.nomeSocial = nomeSocial;
        this.cargoAtual = cargoAtual;
        this.dataEntradaCargo = dataEntradaCargo;
        this.dataSaidaCargo = dataSaidaCargo;
        this.funcaoAtual = funcaoAtual;
        this.competencia = competencia;
        this.dadosDiarios = List.copyOf(dadosDiarios);
        this.totalHorasPrevistas = totalHorasPrevistas;
        this.totalHorasTrabalhadas = totalHorasTrabalhadas;
        this.totalHorasExcedentes = totalHorasExcedentes;
        this.totalHorasDevidas = totalHorasDevidas;
        this.totalHorasAbonadas = totalHorasAbonadas;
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

    public String getNomeFuncionario() {
        return nomeFuncionario;
    }

    public String getNomeSocial() {
        return nomeSocial;
    }

    public String getCargoAtual() {
        return cargoAtual;
    }

    public LocalDate getDataEntradaCargo() {
        return dataEntradaCargo;
    }

    public LocalDate getDataSaidaCargo() {
        return dataSaidaCargo;
    }

    public String getFuncaoAtual() {
        return funcaoAtual;
    }

    public YearMonth getCompetencia() {
        return competencia;
    }

    public List<DiaFolhaPontoDTO> getDadosDiarios() {
        return dadosDiarios;
    }

    public int getTotalHorasPrevistas() {
        return totalHorasPrevistas;
    }

    public int getTotalHorasTrabalhadas() {
        return totalHorasTrabalhadas;
    }

    public int getTotalHorasExcedentes() {
        return totalHorasExcedentes;
    }

    public int getTotalHorasDevidas() {
        return totalHorasDevidas;
    }

    public int getTotalHorasAbonadas() {
        return totalHorasAbonadas;
    }

    @Override
    public String toString() {
        return "FolhaPonto{" +
                "id=" + id +
                ", funcionarioId=" + funcionarioId +
                ", nomeFuncionario='" + nomeFuncionario + '\'' +
                ", nomeSocial='" + nomeSocial + '\'' +
                ", cargoAtual='" + cargoAtual + '\'' +
                ", dataEntradaCargo=" + dataEntradaCargo +
                ", dataSaidaCargo=" + dataSaidaCargo +
                ", funcaoAtual='" + funcaoAtual + '\'' +
                ", competencia=" + competencia +
                ", dadosDiarios=" + dadosDiarios +
                ", totalHorasPrevistas=" + totalHorasPrevistas +
                ", totalHorasTrabalhadas=" + totalHorasTrabalhadas +
                ", totalHorasExcedentes=" + totalHorasExcedentes +
                ", totalHorasDevidas=" + totalHorasDevidas +
                ", totalHorasAbonadas=" + totalHorasAbonadas +
                '}';
    }

}
