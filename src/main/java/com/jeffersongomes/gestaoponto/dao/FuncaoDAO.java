package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.config.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.Funcao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

public final class FuncaoDAO extends AbstractDAO<Funcao> {

    private static final String TABLE = "funcao";

    public FuncaoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public Funcao insert(Funcao c) {

        String sql = """
                INSERT INTO funcao
                (nome)
                VALUES (?)
                """;

        return execute("inserir função", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, c);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        c.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID da função inserida."
                        );
                    }
                }

                return c;
            }
        });
    }


    @Override
    public void update(Funcao c) {

        String sql = """
                UPDATE funcao SET
                    nome = ?
                WHERE id = ?
                """;

        execute("atualizar função", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, c);
                stmt.setLong(2, c.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhuma função encontrada para atualizar. ID: "
                                    + c.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, Funcao c) throws SQLException {
        stmt.setString(1, c.getNome());
    }


    @Override
    protected Funcao mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        return new Funcao(
                id,
                nome
        );
    }
}

