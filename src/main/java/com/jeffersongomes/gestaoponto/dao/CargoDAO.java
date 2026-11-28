package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.config.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.Cargo;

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
    public Cargo insert(Cargo c) {

        String sql = """
                INSERT INTO cargo
                (nome)
                VALUES (?)
                """;

        return execute("inserir cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, c);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        c.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do cargo inserido."
                        );
                    }
                }

                return c;
            }
        });
    }


    @Override
    public void update(Cargo c) {

        String sql = """
                UPDATE cargo SET
                    nome = ?
                WHERE id = ?
                """;

        execute("atualizar cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, c);
                stmt.setLong(2, c.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum cargo encontrado para atualizar. ID: "
                                    + c.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, Cargo c) throws SQLException {
        stmt.setString(1, c.getNome());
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

