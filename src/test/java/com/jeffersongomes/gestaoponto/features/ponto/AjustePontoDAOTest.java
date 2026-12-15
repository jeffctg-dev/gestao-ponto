package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.BaseDAOTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class AjustePontoDAOTest extends BaseDAOTest {

    private AjustePontoDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS ajuste_ponto (
                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                     data TEXT NOT NULL,
                     hora TEXT NOT NULL,
                     operacao TEXT NOT NULL
                         CHECK (operacao IN ('INCLUSAO', 'DESCONSIDERACAO')),
                     justificativa TEXT NOT NULL,
                     funcionario_id INTEGER NOT NULL,
                     marcacao_ponto_id INTEGER,
                
                     FOREIGN KEY (funcionario_id)
                         REFERENCES funcionario(id),
                
                     FOREIGN KEY (marcacao_ponto_id)
                         REFERENCES marcacao_ponto(id),
                
                     CHECK (
                         (operacao = 'INCLUSAO' AND marcacao_ponto_id IS NULL)
                         OR
                         (operacao = 'DESCONSIDERACAO' AND marcacao_ponto_id IS NOT NULL)
                     )
                 );
                """);

        executarSQL("""
                CREATE TABLE IF NOT EXISTS marcacao_ponto (
                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                       id_ponto TEXT NOT NULL,
                       data_hora TEXT NOT NULL,
                       UNIQUE (id_ponto, data_hora)
                   );
                """);

        executarSQL("""
                CREATE TABLE IF NOT EXISTS funcionario (
                    id INTEGER PRIMARY KEY AUTOINCREMENT
                )
                """);
    }

    @BeforeEach
    void setUpDAO() throws SQLException {
        dao = new AjustePontoDAO(databaseConnection);
        executarSQL("INSERT INTO marcacao_ponto VALUES ('1', '98013174', '2022-11-24 14:34:47')");
        executarSQL("INSERT INTO marcacao_ponto VALUES ('2', '98013174', '2022-11-25 12:32:51')");
        executarSQL("INSERT INTO funcionario (id) VALUES (1)");
        executarSQL("INSERT INTO funcionario (id) VALUES (2)");


    }

    // INSERT

    @Test
    @DisplayName("Deve inserir ajuste de ponto")
    void deveInserirAjustePonto() {
        AjustePonto ajuste = criarAjustePontoValido();

        dao.insert(ajuste);

        assertNotNull(ajuste.getId());
        assertTrue(ajuste.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados do ajuste de ponto")
    void devePersistirDadosDoAjustePonto() {
        AjustePonto ajuste = criarAjustePontoValido();

        dao.insert(ajuste);

        AjustePonto encontrado = dao.findById(ajuste.getId());

        assertNotNull(encontrado);
        assertEquals(ajuste.getData(), encontrado.getData());
        assertEquals(ajuste.getHora(), encontrado.getHora());
        assertEquals(ajuste.getOperacao(), encontrado.getOperacao());
        assertEquals(ajuste.getJustificativa(), encontrado.getJustificativa());
        assertEquals(ajuste.getFuncionarioId(), encontrado.getFuncionarioId());
        assertEquals(ajuste.getMarcacaoPontoId(), encontrado.getMarcacaoPontoId());

    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar ajuste de ponto pelo ID")
    void deveBuscarAjustePontoPorId() {
        AjustePonto ajuste = criarAjustePontoValido();
        dao.insert(ajuste);

        AjustePonto encontrado = dao.findById(ajuste.getId());

        assertNotNull(encontrado);
        assertEquals(ajuste.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("Deve retornar null para ajustes inexistente")
    void deveRetornarNullParaAjustePontoInexistente() {
        AjustePonto encontrado = dao.findById(999L);

        assertNull(encontrado);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todos os ajustes de ponto")
    void deveRetornarTodosAjustePontos() {
        AjustePonto primeiro = criarAjustePontoValido();
        AjustePonto segundo = criarAjustePontoValido(
                LocalDate.of(2010,12,31),
                LocalTime.of(12,30,30),
                AjustePonto.Operacao.DESCONSIDERACAO,
                "Acidental",
                2L,
                2L
        );

        dao.insert(primeiro);
        dao.insert(segundo);

        List<AjustePonto> ajustes = dao.findAll();

        assertEquals(2, ajustes.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver ajustes de ponto")
    void deveRetornarListaVazia() {
        List<AjustePonto> ajustes = dao.findAll();

        assertNotNull(ajustes);
        assertTrue(ajustes.isEmpty());
    }

    // DELETE BY ID

    @Test
    @DisplayName("Deve excluir ajuste pelo ID")
    void deveExcluirAjustePontoPorId() {
        AjustePonto ajuste = criarAjustePontoValido();
        dao.insert(ajuste);

        dao.deleteById(ajuste.getId());

        AjustePonto encontrado = dao.findById(ajuste.getId());

        assertNull(encontrado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao excluir ajuste inexistente")
    void deveLancarExcecaoAoExcluirAjustePontoInexistente() {
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> dao.deleteById(999L)
        );

        assertEquals(
                "Nenhum registro encontrado para excluir. ID: 999",
                exception.getMessage()
        );
    }

    private AjustePonto criarAjustePontoValido() {
        return criarAjustePontoValido(
                LocalDate.of(2000,1,1),
                LocalTime.of(0,0,0),
                AjustePonto.Operacao.DESCONSIDERACAO,
                "Duplicado",
                1L,
                1L
        );
    }

    private AjustePonto criarAjustePontoValido(
            LocalDate data,
            LocalTime hora,
            AjustePonto.Operacao operacao,
            String justificativa,
            Long funcionarioId,
            Long marcacaoPontoId
    ) {
        return new AjustePonto(
                null,
                data,
                hora,
                operacao,
                justificativa,
                funcionarioId,
                marcacaoPontoId
        );
    }
}
