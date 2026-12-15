package com.jeffersongomes.gestaoponto.features.ponto;


import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class AjustePontoDAO extends AbstractDAO<AjustePonto> {

    private static final String TABLE = "ajuste_ponto";

    public AjustePontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public AjustePonto insert(AjustePonto entity) {

        String sql = """
                INSERT INTO ajuste_ponto
                (data, hora, operacao, justificativa, funcionario_id, marcacao_ponto_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        return execute("inserir ajuste de ponto", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do ajuste de ponto inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }

    @Override
    public void update(AjustePonto entity) {

        String sql = """
                UPDATE ajuste_ponto SET
                    data = ?,
                    hora = ?,
                    operacao = ?,
                    justificativa = ?,
                    funcionario_id = ?,
                    marcacao_ponto_id
                WHERE id = ?
                """;

        execute("atualizar ajuste de ponto", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(7, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum ajuste de ponto encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt, AjustePonto entity) throws SQLException {

        stmt.setString(1, entity.getData().toString());
        stmt.setString(2, entity.getHora().toString());
        stmt.setString(3, entity.getOperacao().toString());
        stmt.setString(4, entity.getJustificativa());
        stmt.setLong(5, entity.getFuncionarioId());

        if (entity.getMarcacaoPontoId() != null) {
            stmt.setLong(6, entity.getMarcacaoPontoId());
        } else {
            stmt.setNull(6, java.sql.Types.BIGINT);
        }
    }

    @Override
    protected AjustePonto mapToEntity(ResultSet rs) throws SQLException {

        Long id = rs.getLong("id");
        String dataStr = rs.getString("data");
        LocalDate data = dataStr != null ? LocalDate.parse(dataStr) : null;
        LocalTime hora = DateTimeUtils.ResultSetToLocalTimeOrNull(rs, "hora");
        AjustePonto.Operacao operacao = AjustePonto.Operacao.valueOf(rs.getString("operacao"));
        String justificativa = rs.getString("justificativa");
        Long funcionarioId = rs.getLong("funcionario_id");
        Long marcacaoPontoId = rs.getLong("marcacao_ponto_id");


        return new AjustePonto(
                id,
                data,
                hora,
                operacao,
                justificativa,
                funcionarioId,
                marcacaoPontoId
        );
    }

    public List<AjustePonto> findAllByFuncionario(Long funcionarioId) {
        Objects.requireNonNull(funcionarioId);

        return execute("buscar ajustes de ponto do funcionário", conn -> {

            String sql = "SELECT * FROM ajuste_ponto WHERE funcionario_id = ?";

            List<AjustePonto> ajustes = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        AjustePonto ajuste = mapToEntity(rs);

                        ajustes.add(ajuste);
                    }
                }
            }

            return ajustes;

        });

    }

    public List<AjustePonto> findAllByFuncionarioAndCompetencia(
            Long funcionarioId,
            YearMonth periodo) {

        String sql = """
            SELECT *
            FROM ajuste_ponto
            WHERE funcionario_id = ?
              AND data >= ?
              AND data < ?
            ORDER BY data, hora
            """;

        String inicio = periodo.atDay(1).toString();
        String fim = periodo.plusMonths(1).atDay(1).toString();

        return execute("buscar ajustes de ponto por funcionário e período", conn -> {
            List<AjustePonto> ajustes = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, funcionarioId);
                stmt.setString(2, inicio);
                stmt.setString(3, fim);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        ajustes.add(mapToEntity(rs));
                    }
                }
            }

            return ajustes;
        });
    }

}

