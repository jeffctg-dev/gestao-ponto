package com.jeffersongomes.gestaoponto.dao;


import com.jeffersongomes.gestaoponto.config.DatabaseConnection;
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
    public Funcionario insert(Funcionario f) {

        String sql = """
                INSERT INTO funcionario
                (cpf, nome, data_nascimento, matricula, data_admissao,
                 regime_trabalho, cargo_id, funcao_id, id_ponto, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        return execute("inserir funcionário", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, f);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        f.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID do funcionário inserido."
                        );
                    }
                }

                return f;
            }
        });
    }


    @Override
    public void update(Funcionario f) {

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

                mapToStatement(stmt, f);
                stmt.setLong(11, f.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhum funcionário encontrado para atualizar. ID: "
                                    + f.getId()
                    );
                }

                return null;
            }
        });
    }


    private void mapToStatement(
            PreparedStatement stmt, Funcionario f) throws SQLException {

        stmt.setString(1, f.getCpf());
        stmt.setString(2, f.getNome());

        stmt.setString(3, f.getDataNascimento().toString());

        stmt.setString(4, f.getMatricula());

        stmt.setString(5, f.getDataAdmissao().toString());
        stmt.setString(6, f.getRegimeTrabalho().name());

        stmt.setLong(7, f.getCargoId());

        if (f.getFuncaoId() != null) {
            stmt.setLong(8, f.getFuncaoId());
        } else {
            stmt.setNull(8, Types.BIGINT);
        }

        stmt.setString(9, f.getIdPonto());
        stmt.setBoolean(10, f.isAtivo());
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

