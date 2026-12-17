package com.jeffersongomes.gestaoponto;

import com.jeffersongomes.gestaoponto.config.AppContainer;
import com.jeffersongomes.gestaoponto.config.AppInfo;
import com.jeffersongomes.gestaoponto.config.AppInitializer;
import com.jeffersongomes.gestaoponto.shared.ui.navigation.ScreenManager;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class App extends Application {

    private static final Logger logger = Logger.getLogger(App.class.getName());
    private AppContainer container;

    @Override
    public void start(Stage stage) {
        try {
            container = AppInitializer.initialize();
            ScreenManager.initialize(container);

            stage.setTitle(AppInfo.NOME_SISTEMA);
            stage.setWidth(1920);
            stage.setHeight(1080);

            // TODO solicitar cadastro de dados da empresa antes de abrir demais opções do programa
            ScreenManager.trocarCena(stage, "/com/jeffersongomes/gestaoponto/view/principal.fxml");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Falha crítica ao iniciar a aplicação", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

}

