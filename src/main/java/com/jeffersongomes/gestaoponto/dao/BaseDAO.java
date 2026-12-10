package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseDAO {

    protected final DatabaseConnection databaseConnection;
    protected final Logger logger;

    protected BaseDAO(DatabaseConnection databaseConnection) {
        this.databaseConnection = Objects.requireNonNull(databaseConnection);
        this.logger = Logger.getLogger(getClass().getName());
    }

    @FunctionalInterface
    protected interface SqlOperation<T> {
        T execute(Connection connection) throws SQLException;
    }

    protected final <T> T execute(String operation, SqlOperation<T> action) {

        try (Connection conn = databaseConnection.getConnection()) {
            return action.execute(conn);

        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Erro ao executar operação DAO: " + operation,
                    e
            );

            throw new RuntimeException(
                    "Falha na operação de persistência: " + operation,
                    e
            );
        }
    }

    protected final <T> T execute(
            Connection connection,
            String operation,
            SqlOperation<T> action) {

        try {
            return action.execute(connection);

        } catch (SQLException e) {
            logger.log(
                    Level.SEVERE,
                    "Erro ao executar operação DAO: " + operation,
                    e
            );

            throw new RuntimeException(
                    "Falha na operação de persistência: " + operation,
                    e
            );
        }
    }

    protected final <T> T executeTransaction(
            String operation,
            SqlOperation<T> action) {

        try (Connection conn = databaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                T result = action.execute(conn);
                conn.commit();

                return result;

            } catch (Exception e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (Exception e) {

            logger.log(
                    Level.SEVERE,
                    "Erro ao executar transação DAO: " + operation,
                    e
            );

            throw new RuntimeException(
                    "Falha na transação: " + operation,
                    e
            );
        }
    }

}
