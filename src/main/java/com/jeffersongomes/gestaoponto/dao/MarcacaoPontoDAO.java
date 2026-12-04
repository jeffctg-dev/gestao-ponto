package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.model.MarcacaoPonto;
import com.jeffersongomes.gestaoponto.util.DateTimeUtils;

import java.sql.PreparedStatement;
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


}
