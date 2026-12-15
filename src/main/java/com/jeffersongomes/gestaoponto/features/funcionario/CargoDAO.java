package com.jeffersongomes.gestaoponto.features.funcionario;


import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

public final class CargoDAO extends AbstractDAO<Cargo> {

    private static final String TABLE = "cargo";

    public CargoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public Cargo insert(Cargo entity) {

        String sql = """
                INSERT INTO cargo
                (nome)
                VALUES (?)
                """;

        return execute("inserir cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do cargo inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }


    @Override
    public void update(Cargo entity) {

        String sql = """
                UPDATE cargo SET
                    nome = ?
                WHERE id = ?
                """;

        execute("atualizar cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(2, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum cargo encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, Cargo entity) throws SQLException {
        stmt.setString(1, entity.getNome());
    }


    @Override
    protected Cargo mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        return new Cargo(
                id,
                nome
        );
    }
}

