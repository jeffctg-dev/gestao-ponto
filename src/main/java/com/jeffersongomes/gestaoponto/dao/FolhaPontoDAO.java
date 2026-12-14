package com.jeffersongomes.gestaoponto.dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.jeffersongomes.gestaoponto.dto.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.model.FolhaPonto;
import com.jeffersongomes.gestaoponto.util.JsonManager;
import com.jeffersongomes.gestaoponto.database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public final class FolhaPontoDAO extends AbstractDAO<FolhaPonto> {

    private static final String TABLE = "folha_ponto";

    public FolhaPontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection, TABLE, "id");
    }

    @Override
    public FolhaPonto insert(FolhaPonto entity) {

        Objects.requireNonNull(entity);

        String sql = """
                INSERT INTO folha_ponto (
                    funcionario_id,
                    nome_funcionario,
                    nome_social,
                    cargo_atual,
                    data_entrada_cargo,
                    data_saida_cargo,
                    funcao_atual,
                    competencia,
                    dados_diarios,
                    total_horas_previstas,
                    total_horas_trabalhadas,
                    total_horas_excedentes,
                    total_horas_devidas,
                    total_horas_abonadas
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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

        Objects.requireNonNull(entity);
        Objects.requireNonNull(entity.getId());

        String sql = """
                UPDATE folha_ponto SET
                    funcionario_id = ?,
                    nome_funcionario = ?,
                    nome_social = ?,
                    cargo_atual = ?,
                    data_entrada_cargo = ?,
                    data_saida_cargo = ?,
                    funcao_atual = ?,
                    competencia = ?,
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

    public Optional<FolhaPonto> findByFuncionarioEPeriodo(
            Long funcionarioId,
            YearMonth periodo) {

        Objects.requireNonNull(funcionarioId);
        Objects.requireNonNull(periodo);

        String sql = """
                SELECT *
                FROM folha_ponto
                WHERE funcionario_id = ?
                  AND mes = ?
                  AND ano = ?
                """;

        return execute("buscar folha de ponto por funcionário e período", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, funcionarioId);
                stmt.setInt(2, periodo.getMonthValue());
                stmt.setInt(3, periodo.getYear());

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {
                        return Optional.of(mapToEntity(rs));
                    }

                    return Optional.empty();
                }
            }
        });
    }

    private void mapToStatement(
            PreparedStatement stmt,
            FolhaPonto entity) throws SQLException {

        stmt.setLong(1, entity.getFuncionarioId());
        stmt.setString(2, entity.getNomeFuncionario());

        if (entity.getNomeSocial() != null) {
            stmt.setString(3, entity.getNomeSocial());
        } else {
            stmt.setNull(3, Types.VARCHAR);
        }

        stmt.setString(4, entity.getCargoAtual());
        stmt.setString(5, entity.getDataEntradaCargo().toString());
        if (entity.getDataSaidaCargo() != null) {
            stmt.setString(6, entity.getDataSaidaCargo().toString());
        } else {
            stmt.setNull(6, java.sql.Types.VARCHAR);
        }

        stmt.setString(7, entity.getFuncaoAtual());

        stmt.setString(8, entity.getCompetencia().toString());

        stmt.setString(
                9,
                JsonManager.serializar(entity.getDadosDiarios())
        );

        stmt.setInt(10, entity.getTotalHorasPrevistas());
        stmt.setInt(11, entity.getTotalHorasTrabalhadas());
        stmt.setInt(12, entity.getTotalHorasExcedentes());
        stmt.setInt(13, entity.getTotalHorasDevidas());
        stmt.setInt(14, entity.getTotalHorasAbonadas());
    }

    @Override
    protected FolhaPonto mapToEntity(ResultSet rs) throws SQLException {

        Long id = rs.getLong("id");
        Long funcionarioId = rs.getLong("funcionario_id");

        String nomeFuncionario = rs.getString("nome_funcionario");
        String nomeSocial = rs.getString("nome_social");

        String cargoAtual = rs.getString("cargo_atual");
        LocalDate dataEntradaCargo = LocalDate.parse(rs.getString("data_entrada_cargo"));
        String dataSaidaCargoStr = rs.getString("data_saida_cargo");
        LocalDate dataSaidaCargo = (dataSaidaCargoStr != null) ? LocalDate.parse(dataSaidaCargoStr) : null;
        String funcaoAtual = rs.getString("funcao_atual");

        YearMonth competencia = YearMonth.parse(rs.getString("competencia"));

        List<DiaFolhaPontoDTO> dadosDiarios =
                JsonManager.desserializar(
                        rs.getString("dados_diarios"),
                        new TypeReference<List<DiaFolhaPontoDTO>>() {}
                );

        int totalHorasPrevistas =
                rs.getInt("total_horas_previstas");

        int totalHorasTrabalhadas =
                rs.getInt("total_horas_trabalhadas");

        int totalHorasExcedentes =
                rs.getInt("total_horas_excedentes");

        int totalHorasDevidas =
                rs.getInt("total_horas_devidas");

        int totalHorasAbonadas =
                rs.getInt("total_horas_abonadas");

        return new FolhaPonto(
                id,
                funcionarioId,
                nomeFuncionario,
                nomeSocial,
                cargoAtual,
                dataEntradaCargo,
                dataSaidaCargo,
                funcaoAtual,
                competencia,
                dadosDiarios,
                totalHorasPrevistas,
                totalHorasTrabalhadas,
                totalHorasExcedentes,
                totalHorasDevidas,
                totalHorasAbonadas
        );
    }
}