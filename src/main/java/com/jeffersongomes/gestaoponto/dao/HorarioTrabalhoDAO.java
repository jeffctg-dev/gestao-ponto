package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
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

    public void insertAll(
            Long jornadaTrabalhoId,
            List<HorarioTrabalho> horarios,
            Connection conn) throws SQLException {

        Objects.requireNonNull(jornadaTrabalhoId);
        Objects.requireNonNull(horarios);
        Objects.requireNonNull(conn);

        List<PeriodoHorario> periodos = new ArrayList<>();

        for (HorarioTrabalho horario : horarios) {

            Long horarioId = insert(jornadaTrabalhoId, horario, conn);

            for (PeriodoHorario periodo : horario.getPeriodos()) {
                periodo.setHorarioTrabalhoId(horarioId);
                periodos.add(periodo);
            }
        }

        periodoHorarioDAO.insertAll(periodos, conn);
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

    public void deleteAllByFuncionario(Long funcionarioId, Connection connection) {
        execute(connection, "excluir horários do funcionário", conn -> {

            String sql = """
                    DELETE FROM horario_trabalho
                    WHERE funcionario_id = ?
                    """;

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setLong(1, funcionarioId);
                stmt.executeUpdate();
            }

            return null;
        });
    }

//    private void insert(
//            HorarioTrabalho horario,
//            Connection connection) throws SQLException {
//
//        String sql = """
//            INSERT INTO horario_trabalho
//                (funcionario_id, dia_semana)
//            VALUES (?, ?, ?, ?)
//            """;
//
//        try (PreparedStatement stmt = connection.prepareStatement(
//                sql, Statement.RETURN_GENERATED_KEYS)) {
//
//            mapToStatement(stmt, horario);
//
//            stmt.executeUpdate();
//
//            try (ResultSet rs = stmt.getGeneratedKeys()) {
//                if (rs.next()) {
//                    horario.setId(rs.getLong(1));
//                } else {
//                    throw new SQLException(
//                            "Não foi possível recuperar o ID do horário inserido."
//                    );
//                }
//            }
//        }
//    }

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

    public List<HorarioTrabalho> findAllByFuncionario(
            Long funcionarioId) {

        Objects.requireNonNull(funcionarioId);

        return execute("buscar horários de trabalho do funcionário", conn -> {

            String sql = """
                    SELECT *
                    FROM horario_trabalho
                    WHERE funcionario_id = ?
                    ORDER BY CASE dia_semana
                        WHEN 'MONDAY' THEN 1
                        WHEN 'TUESDAY' THEN 2
                        WHEN 'WEDNESDAY' THEN 3
                        WHEN 'THURSDAY' THEN 4
                        WHEN 'FRIDAY' THEN 5
                        WHEN 'SATURDAY' THEN 6
                        WHEN 'SUNDAY' THEN 7
                    END
                    """;

            List<HorarioTrabalho> horarios = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        HorarioTrabalho horario = mapToEntity(rs);

                        List<PeriodoHorario> periodos =
                                periodoHorarioDAO.findAllByHorarioTrabalho(
                                        horario.getId(), conn
                                );

                        horario.setPeriodos(periodos);

                        horarios.add(horario);
                    }
                }
            }

            return horarios;
        });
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
                ORDER BY dia_semana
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
