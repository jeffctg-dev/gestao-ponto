package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PeriodoHorarioDAO extends BaseDAO {

    public PeriodoHorarioDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection);
    }

    public void insertAll(
            List<PeriodoHorario> periodos,
            Connection conn) throws SQLException {

        Objects.requireNonNull(periodos);
        Objects.requireNonNull(conn);

        if (periodos.isEmpty()) {
            return;
        }

        String sql = """
            INSERT INTO periodo_horario (
                horario_trabalho_id,
                ordem,
                entrada,
                saida
            )
            VALUES (?, ?, ?, ?)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (PeriodoHorario periodo : periodos) {

                mapToStatement(stmt, periodo);

                stmt.addBatch();
            }

            stmt.executeBatch();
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
