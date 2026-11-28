package com.jeffersongomes.gestaoponto.config;

import java.nio.file.*;

public final class AppPaths {

    private static final String APP_NAME = "gestaoponto";
    private static final Path BASE_DIR = detectBaseDir();

    private AppPaths() {}

    private static Path detectBaseDir() {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            String localAppData = System.getenv("LOCALAPPDATA");
            if (localAppData != null) {
                return Paths.get(localAppData, "GestaoPonto");
            }
        }

        return Paths.get(System.getProperty("user.home"), ".local", "share", APP_NAME);
    }

    public static Path baseDir() {
        return BASE_DIR;
    }

    public static Path dbFile() {
        return BASE_DIR.resolve("database").resolve("gestao_ponto.db");
    }

    public static Path logsDir() {
        return BASE_DIR.resolve("logs");
    }

    public static Path uploadsDir() {
        return BASE_DIR.resolve("uploads");
    }

    public static Path configFile() {
        return BASE_DIR.resolve("config.properties");
    }

    public static void ensureDirectories() {
        try {
            Files.createDirectories(dbFile().getParent());
            Files.createDirectories(logsDir());
            Files.createDirectories(uploadsDir());
        } catch (Exception e) {
            throw new RuntimeException("Falha ao criar diretórios da aplicação", e);
        }
    }
}

