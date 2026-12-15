package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.shared.database.BaseDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MarcacaoPontoDAO extends BaseDAO {

    public MarcacaoPontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection);
    }


    public void saveAll(List<MarcacaoPonto> marcacoes) {
        Objects.requireNonNull(marcacoes);

        String sql = """
                INSERT OR IGNORE INTO marcacao_ponto
                (id_ponto, data_hora)
                VALUES (?, ?)
                """;

        execute("inserir marcações de ponto", conn -> {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (MarcacaoPonto marcacao : marcacoes) {
                    stmt.setString(1, marcacao.getIdPonto());
                    stmt.setString(2, marcacao.getDataHora().toString());
                    stmt.addBatch();
                }

                stmt.executeBatch();
                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

            return null;
        });
    }


    public List<MarcacaoPonto> findAllByFuncionarioAndDate(String idPonto, LocalDate data) {

        Objects.requireNonNull(data);

        return execute("buscar marcações de ponto por data", conn -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            String inicio = data.atStartOfDay().format(formatter);
            String fim = data.plusDays(1).atStartOfDay().format(formatter);

            String sql = """
                    SELECT *
                    FROM marcacao_ponto
                    WHERE data_hora >= ?
                      AND data_hora < ? AND id_ponto = ?
                    ORDER BY data_hora
                    """;

            List<MarcacaoPonto> marcacoes = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, inicio.toString());
                stmt.setString(2, fim.toString());
                stmt.setString(3, idPonto);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        marcacoes.add(mapToEntity(rs));
                    }
                }
            }

            return marcacoes;
        });
    }

    private MarcacaoPonto mapToEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String idPonto = rs.getString("id_ponto");
        LocalDateTime dataHora = LocalDateTime.parse(rs.getString("data_hora"));

        return new MarcacaoPonto(
                id,
                idPonto,
                dataHora
        );
    }

    public List<MarcacaoPonto> findAllByIdPontoAndPeriodo(
            String idPonto,
            YearMonth periodo) {

        String sql = """
            SELECT *
            FROM marcacao_ponto
            WHERE id_ponto = ?
              AND data_hora >= ?
              AND data_hora < ?
            ORDER BY data_hora
            """;

        String inicio = periodo.atDay(1).atStartOfDay().toString();
        String fim = periodo.plusMonths(1).atDay(1).atStartOfDay().toString();

        return execute("buscar marcações por id de ponto e período", conn -> {
            List<MarcacaoPonto> marcacoes = new ArrayList<>();

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, idPonto);
                stmt.setString(2, inicio);
                stmt.setString(3, fim);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        marcacoes.add(mapToEntity(rs));
                    }
                }
            }

            return marcacoes;
        });
    }


}
