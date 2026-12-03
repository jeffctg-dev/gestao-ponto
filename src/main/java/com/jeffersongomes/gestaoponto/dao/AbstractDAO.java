package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public abstract class AbstractDAO<T> extends BaseDAO {

    protected final String tableName;
    protected final String idColumn;

    protected AbstractDAO(
            DatabaseConnection databaseConnection,
            String tableName,
            String idColumn) {

        super(databaseConnection);

        this.tableName = validateIdentifier(tableName);
        this.idColumn = validateIdentifier(idColumn);
    }

    public abstract T insert(T entity);

    public abstract void update(T entity);

    protected abstract T mapToEntity(ResultSet rs) throws SQLException;

    public T findById(Long id) {

        Objects.requireNonNull(id, "ID não pode ser nulo.");

        String sql = "SELECT * FROM " + tableName
                + " WHERE " + idColumn + " = ?";

        return execute("buscar registro por ID", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, id);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {
                        return mapToEntity(rs);
                    }

                    return null;
                }
            }
        });
    }


    public List<T> findAll() {

        String sql = "SELECT * FROM " + tableName;

        return execute("listar registros", conn -> {

            List<T> entities = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    entities.add(mapToEntity(rs));
                }
            }

            return entities;
        });
    }


    public void deleteById(Long id) {

        Objects.requireNonNull(id, "ID não pode ser nulo.");

        String sql = "DELETE FROM " + tableName
                + " WHERE " + idColumn + " = ?";

        execute("excluir registro por ID", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, id);

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum registro encontrado para excluir. ID: " + id
                    );
                }

                return null;
            }
        });
    }


    private static String validateIdentifier(String identifier) {

        Objects.requireNonNull(identifier);

        if (!identifier.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException(
                    "Identificador SQL inválido: " + identifier
            );
        }

        return identifier;
    }

}
