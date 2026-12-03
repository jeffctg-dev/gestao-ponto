package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.enums.DataEspecialTipo;
import com.jeffersongomes.gestaoponto.model.DataEspecial;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.NoSuchElementException;

public class DataEspecialDAO extends AbstractDAO<DataEspecial> {

    private static final String TABLE = "data_especial";

    public DataEspecialDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public DataEspecial insert(DataEspecial entity) {

        String sql = """
                INSERT INTO data_especial (data, descricao, tipo, repetir_anualmente) VALUES (?, ?, ?, ?)
                """;

        return execute("inserir data especial", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID da data especial inserida."
                        );
                    }
                }

                return entity;
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt, DataEspecial entity) throws SQLException {
        stmt.setString(1, entity.getData().toString());
        stmt.setString(2, entity.getDescricao());
        stmt.setString(3, entity.getTipo().name());
        stmt.setBoolean(4, entity.isRepetirAnualmente());
    }

    @Override
    public void update(DataEspecial entity) {

        String sql = """
                UPDATE data_especial SET
                    data = ?,
                    descricao = ?,
                    tipo = ?,
                    repetir_anualmente = ?
                WHERE id = ?
                """;

        execute("atualizar data especial", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(5, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhuma data especial encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }

    @Override
    protected DataEspecial mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String dataStr = rs.getString("data");
        LocalDate data = dataStr != null ? LocalDate.parse(dataStr) : null;
        String descricao = rs.getString("descricao");
        DataEspecialTipo tipo = DataEspecialTipo.valueOf(rs.getString("tipo"));
        boolean repetirAnualment = rs.getBoolean("repetir_anualmente");

        return new DataEspecial(
                id,
                data,
                descricao,
                tipo,
                repetirAnualment);
    }

}
