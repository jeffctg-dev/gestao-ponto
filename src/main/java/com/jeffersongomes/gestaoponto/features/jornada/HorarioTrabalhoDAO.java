package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.shared.database.BaseDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.*;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HorarioTrabalhoDAO extends BaseDAO {

    private final PeriodoHorarioDAO periodoHorarioDAO;
    private static final String TABLE = "horario_trabalho";

    public HorarioTrabalhoDAO(
            DatabaseConnection databaseConnection,
            PeriodoHorarioDAO periodoHorarioDAO) {

        super(databaseConnection);
        this.periodoHorarioDAO = Objects.requireNonNull(periodoHorarioDAO);
    }

    public void saveAll(
            Long jornadaTrabalhoId,
            List<HorarioTrabalho> horarios,
            Connection conn) throws SQLException {

        Objects.requireNonNull(jornadaTrabalhoId);
        Objects.requireNonNull(horarios);
        Objects.requireNonNull(conn);

        if (horarios.isEmpty()) {
            throw new IllegalArgumentException(
                    "A jornada de trabalho deve possuir pelo menos um horário."
            );
        }

        for (HorarioTrabalho horario : horarios) {

            horario.setJornadaTrabalhoId(jornadaTrabalhoId);

            Long horarioId;

            if (horario.getId() == null) {
                horarioId = insert(jornadaTrabalhoId, horario, conn);
                horario.setId(horarioId);
            } else {
                update(jornadaTrabalhoId, horario, conn);
                horarioId = horario.getId();
            }

            periodoHorarioDAO.saveAll(
                    horarioId,
                    horario.getPeriodos(),
                    conn
            );
        }
    }

    private Long insert(
            Long jornadaTrabalhoId,
            HorarioTrabalho entity,
            Connection conn) throws SQLException {

        String sql = """
                INSERT INTO horario_trabalho (
                    jornada_trabalho_id,
                    dia_semana,
                    dia_ciclo
                )
                VALUES (?, ?, ?)
                """;

        entity.setJornadaTrabalhoId(jornadaTrabalhoId);

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            mapToStatement(stmt, entity);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }

                throw new SQLException(
                        "Não foi possível obter o ID do horário inserido."
                );
            }
        }
    }

    private void update(
            Long jornadaTrabalhoId,
            HorarioTrabalho entity,
            Connection conn) throws SQLException {

        String sql = """
        UPDATE horario_trabalho
        SET
            dia_semana = ?,
            dia_ciclo = ?
        WHERE id = ? AND jornada_trabalho_id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (entity.getDiaSemana() != null) {
                stmt.setInt(1, entity.getDiaSemana().getValue());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }

            if (entity.getDiaCiclo() != null) {
                stmt.setInt(2, entity.getDiaCiclo());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }

            stmt.setLong(3, entity.getId());
            stmt.setLong(4, jornadaTrabalhoId);

            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                        "Horário não encontrado na jornada informada: "
                                + entity.getId()
                );
            }
        }
    }

    private void mapToStatement(PreparedStatement stmt, HorarioTrabalho entity) throws SQLException {
        stmt.setLong(1, entity.getJornadaTrabalhoId());
        if (entity.getDiaSemana() != null) {
            stmt.setInt(2, entity.getDiaSemana().getValue());
        } else {
            stmt.setNull(2, Types.INTEGER);
        }
        if (entity.getDiaCiclo() != null) {
            stmt.setInt(3, entity.getDiaCiclo());
        } else {
            stmt.setNull(3, Types.INTEGER);
        }
    }

    private HorarioTrabalho mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long jornadaTrabalhoId = rs.getLong("jornada_trabalho_id");
        int diaSemanaValue = rs.getInt("dia_semana");
        DayOfWeek diaSemana = rs.wasNull()
                ? null
                : DayOfWeek.of(diaSemanaValue);
        int diaCicloValue = rs.getInt("dia_ciclo");
        Integer diaCiclo = rs.wasNull()
                ? null
                : diaCicloValue;

        return new HorarioTrabalho(
                id,
                jornadaTrabalhoId,
                diaSemana,
                diaCiclo,
                null
        );
    }

    public List<HorarioTrabalho> findAllByJornada(
            Long jornadaTrabalhoId,
            Connection conn) throws SQLException {

        String sql = """
                SELECT *
                FROM horario_trabalho
                WHERE jornada_trabalho_id = ?
                ORDER BY COALESCE(dia_semana, dia_ciclo)
                """;

        List<HorarioTrabalho> horarios = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, jornadaTrabalhoId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    HorarioTrabalho horario = mapToEntity(rs);

                    horario.setPeriodos(
                            periodoHorarioDAO.findAllByHorarioTrabalho(
                                    horario.getId(), conn
                            )
                    );

                    horarios.add(horario);
                }
            }
        }

        return horarios;
    }

}
