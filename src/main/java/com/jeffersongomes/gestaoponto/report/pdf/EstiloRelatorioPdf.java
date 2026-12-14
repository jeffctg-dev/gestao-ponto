package com.jeffersongomes.gestaoponto.report.pdf;

import com.lowagie.text.Font;

public final class EstiloRelatorioPdf {

    private EstiloRelatorioPdf() {
    }

    // Tamanhos de fonte
    public static final float FONTE_TITULO = 16f;
    public static final float FONTE_SUBTITULO = 10f;
    public static final float FONTE_CONTEUDO = 8f;
    public static final float FONTE_CABECALHO = 8f;
    public static final float FONTE_RODAPE = 7f;

    // Preenchimento das células
    public static final float PADDING_CELULA = 3f;
    public static final float PADDING_CABECALHO = 4f;

    // Espessura das bordas
    public static final float ESPESSURA_BORDA = 0.5f;

    public static Font fonteTitulo() {
        return new Font(Font.HELVETICA, FONTE_TITULO, Font.BOLD);
    }

    public static Font fonteSubtitulo() {
        return new Font(Font.HELVETICA, FONTE_SUBTITULO, Font.BOLD);
    }

    public static Font fonteConteudo() {
        return new Font(Font.HELVETICA, FONTE_CONTEUDO, Font.NORMAL);
    }

    public static Font fonteCabecalho() {
        return new Font(Font.HELVETICA, FONTE_CABECALHO, Font.BOLD);
    }

    public static Font fonteRodape() {
        return new Font(Font.HELVETICA, FONTE_RODAPE, Font.NORMAL);
    }
}