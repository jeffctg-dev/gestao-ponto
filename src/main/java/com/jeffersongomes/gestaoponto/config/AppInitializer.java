package com.jeffersongomes.gestaoponto.config;

import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseInitializer;
import com.jeffersongomes.gestaoponto.shared.logging.LoggerConfig;

import java.util.List;
import java.util.logging.Logger;

public final class AppInitializer {

    private static final Logger logger = Logger.getLogger(AppInitializer.class.getName());

    private AppInitializer() {
    }

    public static AppContainer initialize() throws Exception {
        logger.info("Iniciando sistema...");

        AppPaths.ensureDirectories();
        LoggerConfig.configurar(AppPaths.logsDir().resolve("gestaoponto.log").toString());

        DatabaseConnection connection = new DatabaseConnection(AppPaths.dbFile());
        DatabaseInitializer initializer = new DatabaseInitializer(
                connection,
                List.of("/com/jeffersongomes/gestaoponto/sql/schema.sql"),
                AppPaths.dbFile()
        );

        initializer.inicializarBanco();
        logger.info("Banco de dados inicializado com sucesso.");

        return new AppContainer(connection);
    }
}
