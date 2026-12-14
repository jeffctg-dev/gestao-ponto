package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.enums.AusenciaTipo;
import com.jeffersongomes.gestaoponto.model.Ausencia;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class AusenciaDAO extends AbstractDAO<Ausencia> {

    private static final String TABLE = "ausencia";

    public AusenciaDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public Ausencia insert(Ausencia entity) {

        String sql = """
            INSERT INTO ausencia
            (tipo, data_inicio, data_fim, funcionario_id)
            VALUES (?, ?, ?, ?)
        """;

        return execute("inserir ausencia", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do ausencia inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }


    @Override
    public void update(Ausencia entity) {

        String sql = """
                UPDATE ausencia SET
                    tipo = ?,
                    data_inicio = ?,
                    data_fim = ?,
                    funcionario_id = ?
                WHERE id = ?
                """;

        execute("atualizar ausencia", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(5, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum ausencia encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, Ausencia entity) throws SQLException {
        stmt.setString(1, entity.getTipo().name());
        stmt.setString(2, entity.getDataInicio().toString());
        stmt.setString(3, entity.getDataFim().toString());
        stmt.setLong(4, entity.getFuncionarioId());
    }


    @Override
    protected Ausencia mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getObject("id") != null ? rs.getLong("id") : null;
        String tipoStr = rs.getString("tipo");
        AusenciaTipo tipo = tipoStr != null ? AusenciaTipo.valueOf(tipoStr) : null;
        String dataInicioStr = rs.getString("data_inicio");
        LocalDate dataInicio = dataInicioStr != null ? LocalDate.parse(dataInicioStr) : null;
        String dataFimStr = rs.getString("data_fim");
        LocalDate dataFim = dataFimStr != null ? LocalDate.parse(dataFimStr) : null;
        Long funcionarioId = rs.getObject("funcionario_id") != null ? rs.getLong("funcionario_id") : null;


        return new Ausencia(id, tipo, dataInicio, dataFim, funcionarioId);
    }

    public List<Ausencia> findAllByFuncionario(Long funcionarioId) {
        Objects.requireNonNull(funcionarioId);

        return execute("buscar ausencia do funcionário", conn -> {

            String sql = "SELECT * FROM ausencia WHERE funcionario_id = ?";

            List<Ausencia> ausencias = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        Ausencia ajuste = mapToEntity(rs);

                        ausencias.add(ajuste);
                    }
                }
            }

            return ausencias;

        });

    }

    public List<Ausencia> findAllByFuncionarioAndPeriodo(
            Long funcionarioId,
            YearMonth periodo) {

        String sql = """
            SELECT *
            FROM ausencia
            WHERE funcionario_id = ?
              AND data_inicio < ?
              AND data_fim >= ?
            ORDER BY data_inicio
            """;

        String inicio = periodo.atDay(1).toString();
        String fim = periodo.plusMonths(1).atDay(1).toString();

        return execute("buscar ausências por funcionário e período", conn -> {
            List<Ausencia> ausencias = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, funcionarioId);
                stmt.setString(2, fim);
                stmt.setString(3, inicio);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        ausencias.add(mapToEntity(rs));
                    }
                }
            }

            return ausencias;
        });
    }

}

