package com.jeffersongomes.gestaoponto.model;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;

import java.time.LocalDate;
import java.util.Objects;

public class Funcionario {

    private Long id;
    private String cpf;
    private String nome;
    private String nomeSocial;
    private LocalDate dataNascimento;
    private String idPonto;

    public Funcionario(Long id, String cpf, String nome, String nomeSocial, LocalDate dataNascimento, String idPonto) {
        this.id = id;
        this.cpf = cpf;
        this.nome = nome;
        this.nomeSocial = nomeSocial;
        this.dataNascimento = dataNascimento;
        this.idPonto = idPonto;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public String getNomeSocial() {
        return nomeSocial;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getIdPonto() {
        return idPonto;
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
                ", nomeSocial='" + nomeSocial + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", idPonto='" + idPonto + '\'' +
                '}';
    }

}

