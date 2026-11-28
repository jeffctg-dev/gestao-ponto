package com.jeffersongomes.gestaoponto.util;

import javafx.scene.Scene;

public class CssUtils {

    private static final String CSS_PATH = "/com/jeffersongomes/gestaoponto/css/style.css";

    private CssUtils() {
    }

    public static void aplicarCss(Scene scene) {
        scene.getStylesheets().add(CssUtils.class.getResource(CSS_PATH).toExternalForm());
    }
}
