package com.jeffersongomes.gestaoponto.model;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;

import java.time.LocalDate;
import java.util.Objects;

public class Funcionario {

    private Long id;
    private String cpf;
    private String nome;
    private LocalDate dataNascimento;
    private String matricula;
    private LocalDate dataAdmissao;
    private RegimeTrabalho regimeTrabalho;
    private Long cargoId;
    private Long funcaoId;
    private String idPonto;
    private boolean ativo;

    public Funcionario(Long id, String cpf, String nome, LocalDate dataNascimento, String matricula, LocalDate dataAdmissao, RegimeTrabalho regimeTrabalho, Long cargoId, Long funcaoId, String idPonto, boolean ativo) {
        this.id = id;
        this.cpf = cpf;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.matricula = matricula;
        this.dataAdmissao = dataAdmissao;
        this.regimeTrabalho = regimeTrabalho;
        this.cargoId = cargoId;
        this.funcaoId = funcaoId;
        this.idPonto = idPonto;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getMatricula() {
        return matricula;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public RegimeTrabalho getRegimeTrabalho() {
        return regimeTrabalho;
    }

    public Long getCargoId() {
        return cargoId;
    }

    public Long getFuncaoId() {
        return funcaoId;
    }

    public String getIdPonto() {
        return idPonto;
    }

    public boolean isAtivo() {
        return ativo;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Funcionario that = (Funcionario) object;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Funcionario{" +
                "id=" + id +
                ", cpf='" + cpf + '\'' +
                ", nome='" + nome + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", matricula='" + matricula + '\'' +
                ", dataAdmissao=" + dataAdmissao +
                ", regimeTrabalho=" + regimeTrabalho +
                ", cargoId=" + cargoId +
                ", funcaoId=" + funcaoId +
                ", idPonto='" + idPonto + '\'' +
                ", ativo=" + ativo +
                '}';
    }

}

