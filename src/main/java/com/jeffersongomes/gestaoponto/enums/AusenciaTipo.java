package com.jeffersongomes.gestaoponto.enums;

public enum AusenciaTipo {
    ABONO("ABONO"),
    FERIAS("FÉRIAS"),
    LICENCA("LICENÇA");

    private final String descricao;

    AusenciaTipo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
