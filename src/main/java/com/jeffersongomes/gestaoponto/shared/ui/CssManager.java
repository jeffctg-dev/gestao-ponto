package com.jeffersongomes.gestaoponto.shared.ui;

import javafx.scene.Scene;

import java.net.URL;

public final class CssManager {

    private static final String THEME_PATH =
            "/com/jeffersongomes/gestaoponto/css/theme.css";

    private static final String STYLE_PATH =
            "/com/jeffersongomes/gestaoponto/css/style.css";

    private CssManager() {
    }

    public static void aplicarCss(Scene scene) {
        adicionarCss(scene, THEME_PATH);
        adicionarCss(scene, STYLE_PATH);
    }

    private static void adicionarCss(Scene scene, String path) {
        URL cssResource = CssManager.class.getResource(path);

        if (cssResource == null) {
            throw new IllegalStateException(
                    "Arquivo CSS não encontrado: " + path
            );
        }

        scene.getStylesheets().add(cssResource.toExternalForm());
    }
}