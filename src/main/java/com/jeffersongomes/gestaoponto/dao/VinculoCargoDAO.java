package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;
import com.jeffersongomes.gestaoponto.model.VinculoCargo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class VinculoCargoDAO extends AbstractDAO<VinculoCargo> {

    private static final String TABLE = "vinculo_cargo";

    public VinculoCargoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public VinculoCargo insert(VinculoCargo entity) {

        String sql = """
                INSERT INTO vinculo_cargo
                (funcionario_id, matricula, regime_trabalho, cargo_id, data_entrada, data_saida)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        return execute("inserir vínculo de cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do vinculo de cargo inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }

    @Override
    public void update(VinculoCargo entity) {

        String sql = """
                UPDATE vinculo_cargo SET
                    funcionario_id = ?,
                    matricula = ?,
                    regime_trabalho = ?,
                    cargo_id = ?,
                    data_entrada = ?,
                    data_saida = ?
                WHERE id = ?
                """;

        execute("atualizar vínculo de cargo", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(7, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum funcionário cargo encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt, VinculoCargo entity) throws SQLException {
        stmt.setLong(1, entity.getFuncionarioId());
        stmt.setString(2, entity.getMatricula());
        stmt.setString(3, entity.getRegime().toString());
        stmt.setLong(4, entity.getCargoId());
        stmt.setString(5, entity.getDataEntrada().toString());

        LocalDate dataSaida = entity.getDataSaida();
        if (dataSaida != null) {
            stmt.setString(6, dataSaida.toString());
        } else {
            stmt.setNull(6, java.sql.Types.VARCHAR);
        }
    }

    @Override
    protected VinculoCargo mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long funcionarioId = rs.getLong("funcionario_id");
        String matricula = rs.getString("matricula");
        RegimeTrabalho regime = RegimeTrabalho.valueOf(rs.getString("regime_trabalho"));
        Long cargoId = rs.getLong("cargo_id");
        LocalDate dataEntrada = LocalDate.parse(rs.getString("data_entrada"));
        String dataSaidaStr = rs.getString("data_saida");
        LocalDate dataSaida = (dataSaidaStr != null) ? LocalDate.parse(dataSaidaStr) : null;
        return new VinculoCargo(
                id,
                funcionarioId,
                matricula,
                regime,
                cargoId,
                dataEntrada,
                dataSaida
        );
    }

    public List<VinculoCargo> findAllByFuncionario(Long funcionarioId) {
        Objects.requireNonNull(funcionarioId);

        return execute("buscar vínculos de cargo do funcionário", conn -> {

            String sql = "SELECT * FROM vinculo_cargo WHERE funcionario_id = ?";

            List<VinculoCargo> vinculosCargo = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        VinculoCargo vinculoCargo = mapToEntity(rs);

                        vinculosCargo.add(vinculoCargo);
                    }
                }
            }

            return vinculosCargo;

        });

    }

}

