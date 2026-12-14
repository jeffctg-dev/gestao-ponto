package com.jeffersongomes.gestaoponto.report.pdf;

import com.lowagie.text.Document;

public final class DocumentoPdfFactory {

    private DocumentoPdfFactory() {
    }

    public static Document criar() {
        return new Document(
                ConfiguracaoDocumentoPdf.TAMANHO_PAGINA,
                ConfiguracaoDocumentoPdf.MARGEM_ESQUERDA,
                ConfiguracaoDocumentoPdf.MARGEM_DIREITA,
                ConfiguracaoDocumentoPdf.MARGEM_SUPERIOR,
                ConfiguracaoDocumentoPdf.MARGEM_INFERIOR
        );
    }
}
