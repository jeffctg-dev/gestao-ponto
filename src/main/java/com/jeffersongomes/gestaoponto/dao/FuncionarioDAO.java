package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;
import com.jeffersongomes.gestaoponto.model.Funcionario;

import java.sql.*;
import java.time.LocalDate;
import java.util.NoSuchElementException;

public final class FuncionarioDAO extends AbstractDAO<Funcionario> {

    private static final String TABLE = "funcionario";

    public FuncionarioDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public Funcionario insert(Funcionario entity) {

        String sql = """
                INSERT INTO funcionario
                (cpf, nome, data_nascimento, matricula, data_admissao,
                 regime_trabalho, cargo_id, funcao_id, id_ponto, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        return execute("inserir funcionário", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do funcionário inserido."
                        );
                    }
                }

                return entity;
            }
        });
    }


    @Override
    public void update(Funcionario entity) {

        String sql = """
                UPDATE funcionario SET
                    cpf = ?,
                    nome = ?,
                    data_nascimento = ?,
                    matricula = ?,
                    data_admissao = ?,
                    regime_trabalho = ?,
                    cargo_id = ?,
                    funcao_id = ?,
                    id_ponto = ?,
                    ativo = ?
                WHERE id = ?
                """;

        execute("atualizar funcionário", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(11, entity.getId());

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
            PreparedStatement stmt, Funcionario entity) throws SQLException {

        stmt.setString(1, entity.getCpf());
        stmt.setString(2, entity.getNome());

        stmt.setString(3, entity.getDataNascimento().toString());

        stmt.setString(4, entity.getMatricula());

        stmt.setString(5, entity.getDataAdmissao().toString());
        stmt.setString(6, entity.getRegimeTrabalho().name());

        stmt.setLong(7, entity.getCargoId());

        if (entity.getFuncaoId() != null) {
            stmt.setLong(8, entity.getFuncaoId());
        } else {
            stmt.setNull(8, Types.BIGINT);
        }

        stmt.setString(9, entity.getIdPonto());
        stmt.setBoolean(10, entity.isAtivo());
    }


    @Override
    protected Funcionario mapToEntity(ResultSet rs) throws SQLException {

        Long id = rs.getLong("id");

        String cpf = rs.getString("cpf");
        String nome = rs.getString("nome");

        LocalDate dataNascimento =
                LocalDate.parse(rs.getString("data_nascimento"));

        String matricula = rs.getString("matricula");

        LocalDate dataAdmissao =
                LocalDate.parse(rs.getString("data_admissao"));

        RegimeTrabalho regimeTrabalho =
                RegimeTrabalho.valueOf(rs.getString("regime_trabalho"));

        Long cargoId = rs.getLong("cargo_id");

        long funcaoIdValue = rs.getLong("funcao_id");
        Long funcaoId = rs.wasNull() ? null : funcaoIdValue;

        String idPonto = rs.getString("id_ponto");

        boolean ativo = rs.getBoolean("ativo");

        return new Funcionario(
                id,
                cpf,
                nome,
                dataNascimento,
                matricula,
                dataAdmissao,
                regimeTrabalho,
                cargoId,
                funcaoId,
                idPonto,
                ativo
        );
    }
}

