package com.jeffersongomes.gestaoponto;

import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class BaseDAOTest {

    protected DatabaseConnection databaseConnection;
    protected Connection connection;

    private Path dbPath;

    @BeforeEach
    final void setUpDatabase() throws Exception {
        dbPath = Files.createTempFile("gestao-ponto-test-", ".db");

        databaseConnection = new DatabaseConnection(dbPath);
        connection = databaseConnection.getConnection();

        criarTabelas();
    }

    @AfterEach
    final void tearDownDatabase() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }

        Files.deleteIfExists(dbPath);
    }

    protected abstract void criarTabelas() throws SQLException;

    protected void executarSQL(String sql) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }
}