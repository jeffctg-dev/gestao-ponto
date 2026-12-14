package com.jeffersongomes.gestaoponto.report.pdf;

import com.lowagie.text.PageSize;
import com.lowagie.text.Rectangle;

public final class ConfiguracaoDocumentoPdf {

    private ConfiguracaoDocumentoPdf() {
    }

    public static final Rectangle TAMANHO_PAGINA = PageSize.A4;

    public static final float MARGEM_SUPERIOR = 20f;
    public static final float MARGEM_INFERIOR = 20f;
    public static final float MARGEM_ESQUERDA = 25f;
    public static final float MARGEM_DIREITA = 25f;
}