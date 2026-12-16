package com.jeffersongomes.gestaoponto.features.jornada;


import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class JornadaTrabalhoDAO extends AbstractDAO<JornadaTrabalho> {

    private static final String TABLE = "jornada_trabalho";
    private final HorarioTrabalhoDAO horarioTrabalhoDAO;

    public JornadaTrabalhoDAO(DatabaseConnection databaseConnection, HorarioTrabalhoDAO horarioTrabalhoDAO) {
        super(databaseConnection, TABLE, "id");
        this.horarioTrabalhoDAO = horarioTrabalhoDAO;
    }

    public void saveAll(List<JornadaTrabalho> jornadas) {

        Objects.requireNonNull(jornadas);

        if (jornadas.isEmpty()) {
            throw new IllegalArgumentException(
                    "A lista de jornadas não pode estar vazia."
            );
        }

        executeTransaction("salvar jornadas de trabalho", conn -> {

            for (JornadaTrabalho jornada : jornadas) {

                if (jornada.getId() == null) {
                    Long id = insertAll(jornada, conn);
                    jornada.setId(id);
                } else {
                    update(jornada, conn);
                }

                horarioTrabalhoDAO.saveAll(
                        jornada.getId(),
                        jornada.getHorarios(),
                        conn
                );
            }

            return null;
        });
    }

    private Long insertAll(
            JornadaTrabalho jornada,
            Connection conn) throws SQLException {

        String sql = """
            INSERT INTO jornada_trabalho (
                funcionario_id,
                data_inicio,
                data_fim,
                quantidade_dias_ciclo,
                data_inicio_ciclo
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            mapToStatement(stmt, jornada);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }

                throw new SQLException(
                        "Não foi possível obter o ID da jornada inserida."
                );
            }
        }
    }

    private void update(
            JornadaTrabalho entity,
            Connection conn) throws SQLException {

        String sql = """
        UPDATE jornada_trabalho
        SET
            funcionario_id = ?,
            data_inicio = ?,
            data_fim = ?,
            quantidade_dias_ciclo = ?,
            data_inicio_ciclo = ?
        WHERE id = ? AND funcionario_id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            mapToStatement(stmt, entity);
            stmt.setLong(6, entity.getId());
            stmt.setLong(7, entity.getFuncionarioId());

            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                        "Jornada de trabalho não encontrada: " + entity.getId()
                );
            }
        }
    }

    @Override
    public JornadaTrabalho insert(JornadaTrabalho entity) {

        String sql = """
                INSERT INTO jornada_trabalho
                (funcionario_id, data_inicio, data_fim, quantidade_dias_ciclo, data_inicio_ciclo)
                VALUES (?, ?, ?, ?, ?)
                """;

        return execute("inserir jornada de trabalho", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID da jornada de trabalho inserida."
                        );
                    }
                }

                return entity;
            }
        });
    }


    @Override
    public void update(JornadaTrabalho entity) {

        String sql = """
                UPDATE jornada_trabalho SET
                    funcionario_id = ?,
                    data_inicio = ?,
                    data_fim = ?,
                    quantidade_dias_ciclo = ?,
                    data_inicio_ciclo = ?
                WHERE id = ?
                """;

        execute("atualizar jornada de trabalho", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(6, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhuma jornada de trabalho encontrada para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, JornadaTrabalho entity) throws SQLException {
        stmt.setLong(1, entity.getFuncionarioId());
        stmt.setString(2, entity.getDataInicio().toString());
        if (entity.getDataFim() != null) {
            stmt.setString(3, entity.getDataFim().toString());
        } else {
            stmt.setNull(3, java.sql.Types.VARCHAR);
        }
        if (entity.getQuantidadeDiasCiclo() != null) {
            stmt.setInt(4, entity.getQuantidadeDiasCiclo());
        } else {
            stmt.setNull(4, Types.INTEGER);
        }
        if (entity.getDataInicioCiclo() != null) {
            stmt.setString(5, entity.getDataInicioCiclo().toString());
        } else {
            stmt.setNull(5, java.sql.Types.VARCHAR);
        }
    }

    @Override
    protected JornadaTrabalho mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long funcionarioId = rs.getLong("funcionario_id");
        LocalDate dataInicio = LocalDate.parse(rs.getString("data_inicio"));
        String dataFimStr = rs.getString("data_fim");
        LocalDate dataFim = (dataFimStr != null) ? LocalDate.parse(dataFimStr) : null;
        int quantidadeDiasCicloValue = rs.getInt("quantidade_dias_ciclo");
        Integer quantidadeDiasCiclo = rs.wasNull()
                ? null
                : quantidadeDiasCicloValue;
        String dataInicioCicloStr = rs.getString("data_inicio_ciclo");
        LocalDate dataInicioCiclo = (dataInicioCicloStr != null) ? LocalDate.parse(dataInicioCicloStr) : null;

        return new JornadaTrabalho(
                id,
                funcionarioId,
                dataInicio,
                dataFim,
                quantidadeDiasCiclo,
                dataInicioCiclo,
                null
        );
    }

    public List<JornadaTrabalho> findAllByFuncionario(Long funcionarioId) {

        String sql = """
            SELECT *
            FROM jornada_trabalho
            WHERE funcionario_id = ?
            ORDER BY data_inicio
            """;

        return execute("buscar jornadas por funcionário", conn -> {
            List<JornadaTrabalho> jornadas = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, funcionarioId);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        JornadaTrabalho jornada = mapToEntity(rs);

                        jornada.setHorarios(
                                horarioTrabalhoDAO.findAllByJornada(
                                        jornada.getId(), conn
                                )
                        );

                        jornadas.add(jornada);
                    }
                }
            }

            return jornadas;
        });
    }

    public List<JornadaTrabalho> findAllByFuncionarioAndPeriodo(
            Long funcionarioId,
            YearMonth periodo) {

        String sql = """
        SELECT *
        FROM jornada_trabalho
        WHERE funcionario_id = ?
          AND data_inicio <= ?
          AND (data_fim IS NULL OR data_fim >= ?)
        ORDER BY data_inicio
        """;

        return execute("buscar jornadas por funcionário e período", conn -> {
            List<JornadaTrabalho> jornadas = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, funcionarioId);
                stmt.setString(2, periodo.atEndOfMonth().toString());
                stmt.setString(3, periodo.atDay(1).toString());

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        JornadaTrabalho jornada = mapToEntity(rs);

                        jornada.setHorarios(
                                horarioTrabalhoDAO.findAllByJornada(
                                        jornada.getId(), conn
                                )
                        );

                        jornadas.add(jornada);
                    }
                }
            }

            return jornadas;
        });
    }
}

