package com.jeffersongomes.gestaoponto.features.fechamento;

import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.database.DatabaseConnection;

import java.sql.ResultSet;
import java.sql.SQLException;

public class FechamentoPontoDAO extends AbstractDAO<FechamentoPonto> {

    private static final String TABLE = "folha_ponto";

    public FechamentoPontoDAO(DatabaseConnection databaseConnection) {
        super(databaseConnection,  TABLE, "id");
    }

    @Override
    public FechamentoPonto insert(FechamentoPonto entity) {
        return null;
    }

    @Override
    public void update(FechamentoPonto entity) {

    }

    @Override
    protected FechamentoPonto mapToEntity(ResultSet rs) throws SQLException {
        return null;
    }
}
