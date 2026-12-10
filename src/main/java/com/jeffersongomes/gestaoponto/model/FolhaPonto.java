package com.jeffersongomes.gestaoponto.model;

import com.jeffersongomes.gestaoponto.dto.DiaFolhaPontoDTO;

import java.util.List;
import java.util.Objects;

public class FolhaPonto {

    private Long id;
    private Long funcionarioId;
    private String nomeFuncionario;
    private String nomeSocial;
    private int mes;
    private int ano;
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
            int mes,
            int ano,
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
        this.mes = mes;
        this.ano = ano;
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

    public int getMes() {
        return mes;
    }

    public int getAno() {
        return ano;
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
}
