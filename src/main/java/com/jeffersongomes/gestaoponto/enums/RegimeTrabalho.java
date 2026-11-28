package com.jeffersongomes.gestaoponto.enums;

public enum RegimeTrabalho {
    CONCURSADO_EFETIVO("CONCURSADO EFETIVO"),
    CONTRATO_TEMPORARIO("CONTRATO TEMPORÁRIO"),
    CONTRATO_TERCEIRIZADO("CONTRATO TERCEIRIZADO"),
    CONTRATO_CLT("CONTRATO CLT");

    private final String descricao;

    RegimeTrabalho(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
