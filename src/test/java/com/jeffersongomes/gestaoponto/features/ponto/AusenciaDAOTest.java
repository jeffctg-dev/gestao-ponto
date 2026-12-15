package com.jeffersongomes.gestaoponto.features.ponto;

import com.jeffersongomes.gestaoponto.BaseDAOTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class AusenciaDAOTest extends BaseDAOTest {

    private AusenciaDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS ausencia (
                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                     tipo TEXT NOT NULL,
                     data_inicio TEXT NOT NULL,
                     data_fim TEXT NOT NULL,
                     funcionario_id INTEGER NOT NULL,
                     FOREIGN KEY (funcionario_id) REFERENCES funcionario(id),
                     UNIQUE (funcionario_id, data_inicio)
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
        dao = new AusenciaDAO(databaseConnection);
        executarSQL("INSERT INTO funcionario (id) VALUES (1)");
        executarSQL("INSERT INTO funcionario (id) VALUES (2)");
    }

    // INSERT

    @Test
    @DisplayName("Deve inserir ausencia")
    void deveInserirAusencia() {
        Ausencia ausencia = criarAusenciaValida();

        dao.insert(ausencia);

        assertNotNull(ausencia.getId());
        assertTrue(ausencia.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados do ausencia")
    void devePersistirDadosDoAusencia() {
        Ausencia ausencia = criarAusenciaValida();

        dao.insert(ausencia);

        Ausencia encontrado = dao.findById(ausencia.getId());

        assertNotNull(encontrado);
        assertEquals(ausencia.getTipo(), encontrado.getTipo());
        assertEquals(ausencia.getDataInicio(), encontrado.getDataInicio());
        assertEquals(ausencia.getDataFim(), encontrado.getDataFim());
        assertEquals(ausencia.getFuncionarioId(), encontrado.getFuncionarioId());
    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar ausencia pelo ID")
    void deveBuscarAusenciaPorId() {
        Ausencia ausencia = criarAusenciaValida();
        dao.insert(ausencia);

        Ausencia encontrado = dao.findById(ausencia.getId());

        assertNotNull(encontrado);
        assertEquals(ausencia.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("Deve retornar null para ausências inexistente")
    void deveRetornarNullParaAusenciaInexistente() {
        Ausencia encontrado = dao.findById(999L);

        assertNull(encontrado);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todos os ausências")
    void deveRetornarTodasAusencias() {
        Ausencia primeira = criarAusenciaValida();
        Ausencia segunda = criarAusenciaValida(
                Ausencia.AusenciaTipo.ABONO,
                LocalDate.of(2000,7,1),
                LocalDate.of(2000,7,5),
                1L
        );

        dao.insert(primeira);
        dao.insert(segunda);

        List<Ausencia> ausencias = dao.findAll();

        assertEquals(2, ausencias.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver ausências")
    void deveRetornarListaVazia() {
        List<Ausencia> ausencias = dao.findAll();

        assertNotNull(ausencias);
        assertTrue(ausencias.isEmpty());
    }

    // UPDATE

    @Test
    @DisplayName("Deve atualizar ausências")
    void deveAtualizarAAusencia() {
        Ausencia original = criarAusenciaValida();
        dao.insert(original);

        Ausencia atualizado = new Ausencia(
                original.getId(),
                Ausencia.AusenciaTipo.FERIAS,
                LocalDate.of(2000,8,1),
                LocalDate.of(2000,8,30),
                1L
        );

        dao.update(atualizado);

        Ausencia encontrado = dao.findById(original.getId());

        assertNotNull(encontrado);
        assertEquals(Ausencia.AusenciaTipo.FERIAS, encontrado.getTipo());
        assertEquals(Ausencia.AusenciaTipo.FERIAS, encontrado.getTipo());
        assertEquals(LocalDate.of(2000,8,1),encontrado.getDataInicio());
        assertEquals(LocalDate.of(2000,8,30),encontrado.getDataFim());
        assertEquals(1L,encontrado.getFuncionarioId());
    }

    // DELETE BY ID

    @Test
    @DisplayName("Deve excluir ausencia pelo ID")
    void deveExcluirAusenciaPorId() {
        Ausencia ausencia = criarAusenciaValida();
        dao.insert(ausencia);

        dao.deleteById(ausencia.getId());

        Ausencia encontrado = dao.findById(ausencia.getId());

        assertNull(encontrado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao excluir ausencia inexistente")
    void deveLancarExcecaoAoExcluirAusenciaInexistente() {
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> dao.deleteById(999L)
        );

        assertEquals(
                "Nenhum registro encontrado para excluir. ID: 999",
                exception.getMessage()
        );
    }

    private Ausencia criarAusenciaValida() {
        return criarAusenciaValida(
                Ausencia.AusenciaTipo.FERIAS,
                LocalDate.of(2000,1,2),
                LocalDate.of(2000,1,31),
                1L
                );
    }

    private Ausencia criarAusenciaValida(
            Ausencia.AusenciaTipo tipo,
            LocalDate dataInicio,
            LocalDate dataFim,
            Long funcionarioId
    ) {
        return new Ausencia(
                null,
                tipo,
                dataInicio,
                dataFim,
                funcionarioId
        );
    }
}
