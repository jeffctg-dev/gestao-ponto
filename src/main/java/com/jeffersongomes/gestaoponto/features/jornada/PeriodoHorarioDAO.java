package com.jeffersongomes.gestaoponto.features.jornada;

import com.jeffersongomes.gestaoponto.shared.database.BaseDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.shared.util.DateTimeUtils;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PeriodoHorarioDAO extends BaseDAO {

    public PeriodoHorarioDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection);
    }

    public void saveAll(
            Long horarioTrabalhoId,
            List<PeriodoHorario> periodos,
            Connection conn) throws SQLException {

        Objects.requireNonNull(horarioTrabalhoId);
        Objects.requireNonNull(periodos);
        Objects.requireNonNull(conn);

        if (periodos.isEmpty()) {
            throw new IllegalArgumentException(
                    "O horário de trabalho deve possuir pelo menos um período."
            );
        }

        for (PeriodoHorario periodo : periodos) {

            periodo.setHorarioTrabalhoId(horarioTrabalhoId);

            if (periodo.getId() == null) {
                insert(periodo, conn);
            } else {
                update(periodo, conn);
            }
        }
    }

    private void insert(
            PeriodoHorario entity,
            Connection conn) throws SQLException {

        String sql = """
        INSERT INTO periodo_horario (
            horario_trabalho_id,
            ordem,
            entrada,
            saida
        )
        VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            mapToStatement(stmt, entity);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    entity.setId(rs.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível obter o ID do período inserido."
                    );
                }
            }
        }
    }

    private void update(
            PeriodoHorario entity,
            Connection conn) throws SQLException {

        String sql = """
        UPDATE periodo_horario
        SET
            horario_trabalho_id = ?,
            ordem = ?,
            entrada = ?,
            saida = ?
        WHERE id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            mapToStatement(stmt, entity);
            stmt.setLong(5, entity.getId());

            if (stmt.executeUpdate() == 0) {
                throw new SQLException(
                        "Período de horário não encontrado: " + entity.getId()
                );
            }
        }
    }

//    List<PeriodoHorario> findAllByHorarioTrabalho(
//            Long horarioTrabalhoId,
//            Connection connection) {
//
//        Objects.requireNonNull(horarioTrabalhoId);
//        Objects.requireNonNull(connection);
//
//        return execute(connection, "buscar períodos do horário de trabalho", conn -> {
//
//            String sql = """
//                SELECT *
//                FROM periodo_horario
//                WHERE horario_trabalho_id = ?
//                ORDER BY ordem
//                """;
//
//            List<PeriodoHorario> periodos = new ArrayList<>();
//
//            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
//
//                stmt.setLong(1, horarioTrabalhoId);
//
//                try (ResultSet rs = stmt.executeQuery()) {
//                    while (rs.next()) {
//                        periodos.add(mapToEntity(rs));
//                    }
//                }
//            }
//
//            return periodos;
//        });
//    }

    private void mapToStatement(PreparedStatement stmt, PeriodoHorario entity) throws SQLException {
        stmt.setLong(1, entity.getHorarioTrabalhoId());
        stmt.setInt(2, entity.getOrdem());
        stmt.setString(3, DateTimeUtils.formatarHora(entity.getEntrada()));
        stmt.setString(4, DateTimeUtils.formatarHora(entity.getSaida()));
    }

    private PeriodoHorario mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long horarioTrabalhoId = rs.getLong("horario_trabalho_id");
        Integer ordem = rs.getInt("ordem");
        LocalTime entrada = DateTimeUtils.ResultSetToLocalTimeOrNull(rs, "entrada");
        LocalTime saida = DateTimeUtils.ResultSetToLocalTimeOrNull(rs, "saida");

        return new PeriodoHorario(
                id,
                horarioTrabalhoId,
                ordem,
                entrada,
                saida
        );
    }

    public List<PeriodoHorario> findAllByHorarioTrabalho(
            Long horarioTrabalhoId,
            Connection conn) throws SQLException {

        String sql = """
            SELECT *
            FROM periodo_horario
            WHERE horario_trabalho_id = ?
            ORDER BY ordem
            """;

        List<PeriodoHorario> periodos = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, horarioTrabalhoId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    periodos.add(mapToEntity(rs));
                }
            }
        }

        return periodos;
    }

}
