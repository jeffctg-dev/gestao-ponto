package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.database.DatabaseConnection;
import com.jeffersongomes.gestaoponto.dto.FuncionarioFechamentoDTO;
import com.jeffersongomes.gestaoponto.dto.VinculoDiaDTO;
import com.jeffersongomes.gestaoponto.enums.RegimeContratacao;
import com.jeffersongomes.gestaoponto.model.Funcionario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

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


    public List<FuncionarioFechamentoDTO> findAllByPeriodo(YearMonth periodo) {

        LocalDate primeiroDia = periodo.atDay(1);
        LocalDate ultimoDia = periodo.atEndOfMonth();

        String sql = """
            WITH RECURSIVE datas(data) AS (
                SELECT date(?)

                UNION ALL

                SELECT date(data, '+1 day')
                FROM datas
                WHERE data < date(?)
            )

            SELECT
                f.id AS funcionario_id,
                f.nome,
                f.nome_social,
                f.id_ponto,

                d.data,

                vc.id AS vinculo_cargo_id,
                vc.matricula,
                vc.regime_contratacao,
                vc.cargo_id,
                c.nome AS cargo,

                vf.id AS vinculo_funcao_id,
                vf.funcao_id,
                fn.nome AS funcao

            FROM funcionario f

            CROSS JOIN datas d

            LEFT JOIN vinculo_cargo vc
                ON vc.funcionario_id = f.id
                AND vc.data_entrada <= d.data
                AND (vc.data_saida IS NULL OR vc.data_saida >= d.data)

            LEFT JOIN cargo c
                ON c.id = vc.cargo_id

            LEFT JOIN vinculo_funcao vf
                ON vf.vinculo_cargo_id = vc.id
                AND vf.data_inicio <= d.data
                AND (vf.data_fim IS NULL OR vf.data_fim >= d.data)

            LEFT JOIN funcao fn
                ON fn.id = vf.funcao_id

            WHERE EXISTS (
                SELECT 1
                FROM vinculo_cargo vc2
                WHERE vc2.funcionario_id = f.id
                  AND vc2.data_entrada <= date(?)
                  AND (vc2.data_saida IS NULL OR vc2.data_saida >= date(?))
            )

            ORDER BY f.nome, d.data
            """;

        return execute("consultar funcionários para fechamento de ponto", conn -> {

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, primeiroDia.toString());
                stmt.setString(2, ultimoDia.toString());
                stmt.setString(3, ultimoDia.toString());
                stmt.setString(4, primeiroDia.toString());

                try (ResultSet rs = stmt.executeQuery()) {

                    Map<Long, FuncionarioAcumulador> funcionarios =
                            new LinkedHashMap<>();

                    while (rs.next()) {

                        Long funcionarioId = rs.getLong("funcionario_id");

                        FuncionarioAcumulador funcionario = funcionarios.get(funcionarioId);

                        if (funcionario == null) {
                            funcionario = new FuncionarioAcumulador(
                                    funcionarioId,
                                    rs.getString("nome"),
                                    rs.getString("nome_social"),
                                    rs.getString("cargo"),
                                    LocalDate.of(2026,1,1),
                                    LocalDate.of(2026,12,1),
                                    rs.getString("funcao"),
                                    rs.getString("id_ponto")
                            );

                            funcionarios.put(funcionarioId, funcionario);
                        }

                        LocalDate data = LocalDate.parse(rs.getString("data"));

                        Long vinculoCargoId =
                                getNullableLong(rs, "vinculo_cargo_id");

                        Long vinculoFuncaoId =
                                getNullableLong(rs, "vinculo_funcao_id");

                        String matricula = rs.getString("matricula");

                        String regimeTexto = rs.getString("regime_contratacao");

                        RegimeContratacao regimeContratacao =
                                regimeTexto == null
                                        ? null
                                        : RegimeContratacao.valueOf(regimeTexto);

                        Long cargoId = getNullableLong(rs, "cargo_id");
                        String cargo = rs.getString("cargo");

                        Long funcaoId = getNullableLong(rs, "funcao_id");
                        String funcao = rs.getString("funcao");

                        funcionario.adicionarDia(
                                new VinculoDiaDTO(
                                        data,
                                        vinculoCargoId,
                                        vinculoFuncaoId,
                                        matricula,
                                        regimeContratacao,
                                        cargoId,
                                        cargo,
                                        funcaoId,
                                        funcao
                                )
                        );
                    }

                    return funcionarios.values().stream()
                            .map(FuncionarioAcumulador::toDTO)
                            .toList();
                }
            }
        });
    }

    private static Long getNullableLong(
            ResultSet rs, String coluna) throws SQLException {

        long valor = rs.getLong(coluna);

        return rs.wasNull() ? null : valor;
    }

    private static class FuncionarioAcumulador {

        private final Long funcionarioId;
        private final String nome;
        private final String nomeSocial;
        private String cargoAtual;
        private LocalDate dataEntradaCargo;
        private LocalDate dataSaidaCargo;
        private String funcaoAtual;
        private final String idPonto;
        private final List<VinculoDiaDTO> dias = new ArrayList<>();

        private FuncionarioAcumulador(
                Long funcionarioId,
                String nome,
                String nomeSocial,
                String cargoAtual,
                LocalDate dataEntradaCargo,
                LocalDate dataSaidaCargo,
                String funcaoAtual,
                String idPonto) {

            this.funcionarioId = funcionarioId;
            this.nome = nome;
            this.nomeSocial = nomeSocial;
            this.cargoAtual = cargoAtual;
            this.dataEntradaCargo = dataEntradaCargo;
            this.dataSaidaCargo = dataSaidaCargo;
            this.funcaoAtual = funcaoAtual;
            this.idPonto = idPonto;
        }

        private void adicionarDia(VinculoDiaDTO dia) {
            dias.add(dia);
        }

        private FuncionarioFechamentoDTO toDTO() {
            return new FuncionarioFechamentoDTO(
                    funcionarioId,
                    nome,
                    nomeSocial,
                    cargoAtual,
                    dataEntradaCargo,
                    dataSaidaCargo,
                    funcaoAtual,
                    idPonto,
                    dias
            );
        }
    }


}

