package com.jeffersongomes.gestaoponto.report.pdf;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.BaseFont;

import java.io.IOException;
import java.io.InputStream;

public final class FontesPdf {

    private static final String DIRETORIO_FONTES = "/com/jeffersongomes/gestaoponto/fonts/";

    private static final BaseFont REGULAR =
            carregarFonte("SourceSans3-Regular.ttf");

    private static final BaseFont SEMIBOLD =
            carregarFonte("SourceSans3-Semibold.ttf");

    private static final BaseFont BOLD =
            carregarFonte("SourceSans3-Bold.ttf");

    private static final BaseFont ITALIC =
            carregarFonte("SourceSans3-It.ttf");

    private FontesPdf() {
    }

    public static BaseFont regular() {
        return REGULAR;
    }

    public static BaseFont semibold() {
        return SEMIBOLD;
    }

    public static BaseFont bold() {
        return BOLD;
    }

    public static BaseFont italic() {
        return ITALIC;
    }

    private static BaseFont carregarFonte(String arquivo) {
        try (InputStream input = FontesPdf.class
                .getResourceAsStream(DIRETORIO_FONTES + arquivo)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Fonte não encontrada: " + arquivo
                );
            }

            return BaseFont.createFont(
                    arquivo,
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    input.readAllBytes(),
                    null
            );

        } catch (IOException | DocumentException e) {
            throw new IllegalStateException(
                    "Erro ao carregar a fonte: " + arquivo, e
            );
        }
    }
}
