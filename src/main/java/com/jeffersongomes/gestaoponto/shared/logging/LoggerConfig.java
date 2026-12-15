package com.jeffersongomes.gestaoponto.shared.logging;

import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import java.io.File;

public final class LoggerConfig {

    private LoggerConfig() {}

    public static void configurar(String caminhoArquivo) {
        Logger logger = Logger.getLogger("");

        File file = new File(caminhoArquivo);
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }

        try {
            FileHandler fh = new FileHandler(caminhoArquivo, true); // append
            fh.setFormatter(new SimpleFormatter());
            logger.addHandler(fh);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erro ao configurar log em arquivo", e);
        }
    }
}



