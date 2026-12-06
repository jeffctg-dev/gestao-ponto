package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.MarcacaoPonto;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MarcacaoPontoDAO extends BaseDAO{

    public MarcacaoPontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection);
    }

    public void saveAll(List<MarcacaoPonto> marcacoes) {
        Objects.requireNonNull(marcacoes);

        String sql = "INSERT OR IGNORE INTO marcacao_ponto (id_ponto, data_hora) VALUES (?, ?)";

        execute("inserir marcações de ponto", conn ->  {
            try (conn; PreparedStatement stmt = conn.prepareStatement(sql)) {
                conn.setAutoCommit(false);

                for (MarcacaoPonto marcacao : marcacoes) {
                    stmt.setString(1, marcacao.getIdPonto());
                    stmt.setString(2, (DateTimeUtils.formatarDataHora(marcacao.getDataHora())));
                    stmt.addBatch();

                }
                stmt.executeBatch();
                conn.commit();
                conn.setAutoCommit(false);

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
        LocalDateTime dataHora = LocalDateTime.parse(rs.getString("data_hora"), DateTimeUtils.DATE_TIME_FORMATTER);

        return new MarcacaoPonto(
                id,
                idPonto,
                dataHora
        );
    }


}
