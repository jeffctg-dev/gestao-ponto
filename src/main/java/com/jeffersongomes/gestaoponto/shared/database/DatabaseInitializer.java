package com.jeffersongomes.gestaoponto.shared.database;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DatabaseInitializer {

    private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());

    private final DatabaseConnection databaseConnection;
    private final List<String> scripts;
    private final Path dbPath;

    public DatabaseInitializer(DatabaseConnection databaseConnection, List<String> scripts, Path dbPath) {
        this.databaseConnection = databaseConnection;
        this.scripts = scripts;
        this.dbPath = dbPath;
    }

    public void inicializarBanco() {
        try {
            Files.createDirectories(
                    dbPath.getParent() != null
                            ? dbPath.getParent()
                            : Paths.get(".")
            );

            try (Connection conn = databaseConnection.getConnection()) {
                for (String script : scripts) {
                    executarScript(conn, script);
                }
            }

            logger.info("Banco de dados inicializado com sucesso.");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao inicializar banco de dados", e);
            throw new RuntimeException("Falha ao inicializar banco de dados", e);
        }
    }

    private void executarScript(Connection conn, String resourcePath) throws Exception {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Script não encontrado: " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                 Statement stmt = conn.createStatement()) {

                StringBuilder sql = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;

                    sql.append(line).append("\n");
                    if (trimmed.endsWith(";")) {
                        stmt.execute(sql.toString());
                        sql.setLength(0);
                    }
                }
            }
        }
    }

}