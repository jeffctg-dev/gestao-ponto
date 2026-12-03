package com.jeffersongomes.gestaoponto.model;

public class Funcao {

    private Long id;
    private String nome;

    public Funcao(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

}
