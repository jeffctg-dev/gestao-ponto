package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.controller.MainController;

public class AppContainer {
    // -------------------- Conexão --------------------
    private final DatabaseConnection databaseConnection;

    public AppContainer(DatabaseConnection databaseConnection) {
        // Conexão
        this.databaseConnection = databaseConnection;
    }

    // -------------------- Factory de Controllers --------------------
    public MainController createMainController() {
        return new MainController(this);
    }

    public Object createController(Class<?> controllerClass) {
        if (controllerClass == MainController.class) return createMainController();
        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível criar controller: " + controllerClass.getName(), e);
        }
    }
}
