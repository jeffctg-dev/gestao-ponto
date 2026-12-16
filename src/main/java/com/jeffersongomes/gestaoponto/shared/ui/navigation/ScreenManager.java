package com.jeffersongomes.gestaoponto.shared.ui.navigation;

import com.jeffersongomes.gestaoponto.config.AppContainer;
import com.jeffersongomes.gestaoponto.shared.ui.CssManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class ScreenManager {

    private static AppContainer container;

    private ScreenManager() {
    }

    public static void initialize(AppContainer appContainer) {
        container = appContainer;
    }

    public static void trocarCena(Stage stage, String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(ScreenManager.class.getResource(fxml));
            loader.setControllerFactory(container::createController);

            Parent root = loader.load();

            Scene scene = new Scene(root);
            CssManager.aplicarCss(scene);

            stage.setScene(scene);
            stage.centerOnScreen();
            stage.setMaximized(true);
            stage.show();


        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar tela: " + fxml, e);
        }
    }
}
