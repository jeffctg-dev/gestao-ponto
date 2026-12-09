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
                (cpf, nome, nome_social, data_nascimento, id_ponto)
                VALUES (?, ?, ?, ?, ?)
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
                    nome_social = ?,
                    data_nascimento = ?,
                    id_ponto = ?
                WHERE id = ?
                """;

        execute("atualizar funcionário", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(6, entity.getId());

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
        stmt.setString(3, entity.getNomeSocial());
        stmt.setString(4, entity.getDataNascimento().toString());
        stmt.setString(5, entity.getIdPonto());
    }

    @Override
    protected Funcionario mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String cpf = rs.getString("cpf");
        String nome = rs.getString("nome");
        String nomeSocial = rs.getString("nome_social");
        LocalDate dataNascimento =
                LocalDate.parse(rs.getString("data_nascimento"));
        String idPonto = rs.getString("id_ponto");

        return new Funcionario(
                id,
                cpf,
                nome,
                nomeSocial,
                dataNascimento,
                idPonto
        );
    }

}

