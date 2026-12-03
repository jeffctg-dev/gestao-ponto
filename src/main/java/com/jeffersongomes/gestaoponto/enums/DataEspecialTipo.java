package com.jeffersongomes.gestaoponto.enums;

public enum DataEspecialTipo {
    FERIADO("FERIADO"),
    PONTO_FACULTATIVO("PONTO FACULTATIVO");

    private final String descricao;

    DataEspecialTipo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

//    @Override
//    public String toString() {
//        return descricao;
//    }

}
