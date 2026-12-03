package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.HorarioTrabalho;
import com.jeffersongomes.gestaoponto.model.PeriodoHorario;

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
            Long funcionarioId,
            List<HorarioTrabalho> horarios) {

        Objects.requireNonNull(funcionarioId);
        Objects.requireNonNull(horarios);

        execute("substituir horários de trabalho", conn -> {

            conn.setAutoCommit(false);

            try {
                // 1. Excluir horários anteriores
                deleteAllByFuncionario(funcionarioId, conn);

                List<PeriodoHorario> periodos = new ArrayList<>();

                // 2. Inserir horários e preparar os períodos
                for (HorarioTrabalho horario : horarios) {

                    if (!funcionarioId.equals(horario.getFuncionarioId())) {
                        throw new IllegalArgumentException(
                                "Todos os horários devem pertencer ao funcionário informado."
                        );
                    }

                    insert(horario, conn);

                    for (PeriodoHorario periodo : horario.getPeriodos()) {
                        periodo.setHorarioTrabalhoId(horario.getId());
                        periodos.add(periodo);
                    }
                }

                // 3. Inserir todos os períodos
                periodoHorarioDAO.insertAll(periodos, conn);

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

            return null;
        });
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

    private void insert(
            HorarioTrabalho horario,
            Connection connection) throws SQLException {

        String sql = """
            INSERT INTO horario_trabalho
                (dia_semana, funcionario_id)
            VALUES (?, ?)
            """;

        try (PreparedStatement stmt = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            mapToStatement(stmt, horario);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    horario.setId(rs.getLong(1));
                } else {
                    throw new SQLException(
                            "Não foi possível recuperar o ID do horário inserido."
                    );
                }
            }
        }
    }

    private void mapToStatement(PreparedStatement stmt, HorarioTrabalho entity) throws SQLException {
        stmt.setString(1, entity.getDiaSemana().name());
        stmt.setLong(2, entity.getFuncionarioId());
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
        DayOfWeek diaSemana = DayOfWeek.valueOf(rs.getString("dia_semana"));
        Long funcionario_id = rs.getLong("funcionario_id");

        return new HorarioTrabalho(
                id,
                diaSemana,
                funcionario_id,
                null
        );
    }

}
