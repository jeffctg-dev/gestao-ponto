package com.jeffersongomes.gestaoponto.enums;

public enum TurnoTrabalho {
    MATUTINO("MATUTINO"),
    VESPERTINO("VESPERTINO"),
    NOTURNO("NOTURNO"),
    INTEGRAL("INTEGRAL");

    private final String descricao;

    TurnoTrabalho(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

}
