package com.jeffersongomes.gestaoponto.report.pdf.component;

public final class LayoutEspelhoPontoPdf {

    public static final int QUANTIDADE_MARCACOES = 6;
    public static final int QUANTIDADE_COLUNAS_HORAS = 5;
    public static final int QUANTIDADE_COLUNAS = 13;
    public static final int QUANTIDADE_LINHAS_OBSERVACOES = 3;

    private static final float LARGURA_DATA = 40f;
    private static final float LARGURA_DIA = 32f;
    private static final float LARGURA_MARCACOES = 223f;
    private static final float LARGURA_HORAS = 250f;

    private LayoutEspelhoPontoPdf() {
    }

    public static float[] largurasTabelaPrincipal() {

        float marcacao =
                LARGURA_MARCACOES / QUANTIDADE_MARCACOES;

        float hora =
                LARGURA_HORAS / QUANTIDADE_COLUNAS_HORAS;

        return new float[]{
                LARGURA_DATA,
                LARGURA_DIA,
                marcacao, marcacao,
                marcacao, marcacao,
                marcacao, marcacao,
                hora, hora, hora, hora, hora
        };
    }

    public static float[] largurasIdentificacao() {
        return new float[]{
                LARGURA_DATA + LARGURA_DIA + LARGURA_MARCACOES,
                LARGURA_HORAS
        };
    }

    public static float[] largurasCabecalho() {
        return new float[]{4f, 1f};
    }

    public static float[] largurasJornada() {
        return new float[]{1.3f, 2.7f};
    }

    public static float[] largurasAssinaturas() {
        return new float[]{1f, 1f};
    }
}