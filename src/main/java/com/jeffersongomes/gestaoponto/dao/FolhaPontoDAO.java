package com.jeffersongomes.gestaoponto.dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.jeffersongomes.gestaoponto.dto.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.model.FolhaPonto;
import com.jeffersongomes.gestaoponto.util.JsonManager;
import com.jeffersongomes.gestaoponto.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class FolhaPontoDAO extends AbstractDAO<FolhaPonto> {

    private static final String TABLE = "folha_ponto";

    private static final TypeReference<List<DiaFolhaPontoDTO>> TIPO_DADOS_DIARIOS =
            new TypeReference<>() {};

    public FolhaPontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public FolhaPonto insert(FolhaPonto entity) {

        String sql = """
                INSERT INTO folha_ponto (
                    funcionario_id,
                    nome_funcionario,
                    nome_social,
                    mes,
                    ano,
                    dados_diarios,
                    total_horas_previstas,
                    total_horas_trabalhadas,
                    total_horas_excedentes,
                    total_horas_devidas,
                    total_horas_abonadas
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        return execute("inserir folha de ponto", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                mapToStatement(stmt, entity);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {

                    if (rs.next()) {
                        entity.setId(rs.getLong(1));
                    } else {
                        throw new SQLException(
                                "Não foi possível recuperar o ID da folha de ponto inserida."
                        );
                    }
                }

                return entity;
            }
        });
    }

    @Override
    public void update(FolhaPonto entity) {

        String sql = """
                UPDATE folha_ponto SET
                    funcionario_id = ?,
                    nome_funcionario = ?,
                    nome_social = ?,
                    mes = ?,
                    ano = ?,
                    dados_diarios = ?,
                    total_horas_previstas = ?,
                    total_horas_trabalhadas = ?,
                    total_horas_excedentes = ?,
                    total_horas_devidas = ?,
                    total_horas_abonadas = ?
                WHERE id = ?
                """;

        execute("atualizar folha de ponto", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                mapToStatement(stmt, entity);
                stmt.setLong(12, entity.getId());

                int affectedRows = stmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new NoSuchElementException(
                            "Nenhuma folha de ponto encontrada para atualizar. ID: "
                                    + entity.getId()
                    );
                }

                return null;
            }
        });
    }

    public List<FolhaPonto> findByFuncionarioEPeriodo(
            Long funcionarioId, YearMonth periodo) {

        String sql = """
                SELECT *
                FROM folha_ponto
                WHERE funcionario_id = ?
                  AND mes = ?
                  AND ano = ?
                ORDER BY id DESC
                """;

        return execute("consultar folhas de ponto por funcionário e período", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);
                stmt.setInt(2, periodo.getMonthValue());
                stmt.setInt(3, periodo.getYear());

                try (ResultSet rs = stmt.executeQuery()) {

                    List<FolhaPonto> folhas = new ArrayList<>();

                    while (rs.next()) {
                        folhas.add(mapToEntity(rs));
                    }

                    return folhas;
                }
            }
        });
    }

    public List<FolhaPonto> findByMesEAno(int mes, int ano) {

        String sql = """
                SELECT *
                FROM folha_ponto
                WHERE mes = ?
                  AND ano = ?
                ORDER BY funcionario_id, id DESC
                """;

        return execute("consultar folhas de ponto por mês e ano", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, mes);
                stmt.setInt(2, ano);

                try (ResultSet rs = stmt.executeQuery()) {

                    List<FolhaPonto> folhas = new ArrayList<>();

                    while (rs.next()) {
                        folhas.add(mapToEntity(rs));
                    }

                    return folhas;
                }
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt, FolhaPonto entity) throws SQLException {

        stmt.setLong(1, entity.getFuncionarioId());
        stmt.setString(2, entity.getNomeFuncionario());
        stmt.setString(3, entity.getNomeSocial());
        stmt.setInt(4, entity.getMes());
        stmt.setInt(5, entity.getAno());
        stmt.setString(6, JsonManager.serializar(entity.getDadosDiarios()));
        stmt.setInt(7, entity.getTotalHorasPrevistas());
        stmt.setInt(8, entity.getTotalHorasTrabalhadas());
        stmt.setInt(9, entity.getTotalHorasExcedentes());
        stmt.setInt(10, entity.getTotalHorasDevidas());
        stmt.setInt(11, entity.getTotalHorasAbonadas());
    }

    @Override
    protected FolhaPonto mapToEntity(ResultSet rs) throws SQLException {

        Long id = rs.getLong("id");
        Long funcionarioId = rs.getLong("funcionario_id");
        String nomeFuncionario = rs.getString("nome_funcionario");
        String nomeSocial = rs.getString("nome_social");
        int mes = rs.getInt("mes");
        int ano = rs.getInt("ano");

        List<DiaFolhaPontoDTO> dadosDiarios = JsonManager.desserializar(
                rs.getString("dados_diarios"),
                TIPO_DADOS_DIARIOS
        );

        int totalHorasPrevistas = rs.getInt("total_horas_previstas");
        int totalHorasTrabalhadas = rs.getInt("total_horas_trabalhadas");
        int totalHorasExcedentes = rs.getInt("total_horas_excedentes");
        int totalHorasDevidas = rs.getInt("total_horas_devidas");
        int totalHorasAbonadas = rs.getInt("total_horas_abonadas");

        return new FolhaPonto(
                id,
                funcionarioId,
                nomeFuncionario,
                nomeSocial,
                mes,
                ano,
                dadosDiarios,
                totalHorasPrevistas,
                totalHorasTrabalhadas,
                totalHorasExcedentes,
                totalHorasDevidas,
                totalHorasAbonadas
        );
    }
}

