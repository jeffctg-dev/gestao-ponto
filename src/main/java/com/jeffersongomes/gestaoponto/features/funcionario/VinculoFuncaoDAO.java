package com.jeffersongomes.gestaoponto.features.funcionario;


import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class VinculoFuncaoDAO extends AbstractDAO<VinculoFuncao> {

    private static final String TABLE = "vinculo_funcao";

    public VinculoFuncaoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    public void insertAll(
            Long vinculoCargoId,
            List<VinculoFuncao> vinculosFuncao,
            Connection conn
    ) throws SQLException {

        String sql = """
            INSERT INTO vinculo_funcao (
                vinculo_cargo_id,
                funcao_id,
                data_inicio,
                data_fim
            ) VALUES (?, ?, ?, ?)
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (VinculoFuncao vinculoFuncao : vinculosFuncao) {

                vinculoFuncao.setVinculoCargoId(vinculoCargoId);

                mapToStatement(stmt, vinculoFuncao);

                stmt.addBatch();
            }

            stmt.executeBatch();

            stmt.executeBatch();
        }
    }

    @Override
    public VinculoFuncao insert(VinculoFuncao entity) {

        String sql = """
                INSERT INTO vinculo_funcao
                (vinculo_cargo_id, funcao_id, data_inicio, data_fim)
                VALUES (?, ?, ?, ?)
                """;

        return execute("inserir vínculo de função", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do vínculo de função inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }

    @Override
    public void update(VinculoFuncao entity) {

        String sql = """
                UPDATE vinculo_funcao SET
                    vinculo_cargo_id = ?,
                    funcao_id = ?,
                    data_inicio = ?,
                    data_fim = ?
                WHERE id = ?
                """;

        execute("atualizar vínculo de função", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(5, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum funcionário encontrado para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt, VinculoFuncao entity) throws SQLException {
        stmt.setLong(1, entity.getVinculoCargoId());
        stmt.setLong(2, entity.getFuncaoId());
        stmt.setString(3, entity.getDataInicio().toString());

        LocalDate dataFim = entity.getDataFim();
        if (dataFim != null) {
            stmt.setString(4, dataFim.toString());
        } else {
            stmt.setNull(4, java.sql.Types.VARCHAR);
        }
    }

    @Override
    protected VinculoFuncao mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long vinculoCargoId = rs.getLong("vinculo_cargo_id");
        Long funcaoId = rs.getLong("funcao_id");
        LocalDate dataInicio = LocalDate.parse(rs.getString("data_inicio"));
        String dataFimStr = rs.getString("data_fim");
        LocalDate dataFim = (dataFimStr != null) ? LocalDate.parse(dataFimStr) : null;
        return new VinculoFuncao(
                id,
                vinculoCargoId,
                funcaoId,
                dataInicio,
                dataFim
        );
    }

    public List<VinculoFuncao> findAllByFuncionario(Long vinculoCargoId) {
        Objects.requireNonNull(vinculoCargoId);

        return execute("buscar vínculos de função do funcionário", conn -> {

            String sql = "SELECT * FROM vinculo_funcao WHERE vinculo_cargo_id = ?";

            List<VinculoFuncao> vinculosFuncao = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, vinculoCargoId);

                try (ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        VinculoFuncao vinculoFuncao = mapToEntity(rs);

                        vinculosFuncao.add(vinculoFuncao);
                    }
                }
            }

            return vinculosFuncao;

        });

    }

}

