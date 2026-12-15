package com.jeffersongomes.gestaoponto.shared.ui;

import javafx.scene.Scene;

import java.net.URL;

public final class CssManager {

    private static final String CSS_PATH =
            "/com/jeffersongomes/gestaoponto/css/style.css";

    private CssManager() {
    }

    public static void aplicarCss(Scene scene) {
        URL cssResource = CssManager.class.getResource(CSS_PATH);

        if (cssResource == null) {
            throw new IllegalStateException(
                    "Arquivo CSS não encontrado: " + CSS_PATH
            );
        }

        scene.getStylesheets().add(cssResource.toExternalForm());
    }
}