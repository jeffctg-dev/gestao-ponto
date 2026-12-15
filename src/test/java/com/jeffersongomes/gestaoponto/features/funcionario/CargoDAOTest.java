package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.BaseDAOTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class CargoDAOTest extends BaseDAOTest {

    private CargoDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS cargo (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE
                )
                """);
    }

    @BeforeEach
    void setUpDAO() {
        dao = new CargoDAO(databaseConnection);
    }

    // INSERT

    @Test
    @DisplayName("Deve inserir cargo")
    void deveInserirCargo() {
        Cargo cargo = criarCargoValido();

        dao.insert(cargo);

        assertNotNull(cargo.getId());
        assertTrue(cargo.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados do cargo")
    void devePersistirDadosDoCargo() {
        Cargo cargo = criarCargoValido();

        dao.insert(cargo);

        Cargo encontrado = dao.findById(cargo.getId());

        assertNotNull(encontrado);
        assertEquals(cargo.getNome(), encontrado.getNome());
    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar cargo pelo ID")
    void deveBuscarCargoPorId() {
        Cargo cargo = criarCargoValido();
        dao.insert(cargo);

        Cargo encontrado = dao.findById(cargo.getId());

        assertNotNull(encontrado);
        assertEquals(cargo.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("Deve retornar null para cargos inexistente")
    void deveRetornarNullParaCargoInexistente() {
        Cargo encontrado = dao.findById(999L);

        assertNull(encontrado);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todos os cargos")
    void deveRetornarTodosCargos() {
        Cargo primeiro = criarCargoValido();
        Cargo segundo = criarCargoValido(
                "Assessor"
        );

        dao.insert(primeiro);
        dao.insert(segundo);

        List<Cargo> cargos = dao.findAll();

        assertEquals(2, cargos.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver cargos")
    void deveRetornarListaVazia() {
        List<Cargo> cargos = dao.findAll();

        assertNotNull(cargos);
        assertTrue(cargos.isEmpty());
    }

    // UPDATE

    @Test
    @DisplayName("Deve atualizar cargos")
    void deveAtualizarCargo() {
        Cargo original = criarCargoValido();
        dao.insert(original);

        Cargo atualizado = new Cargo(
                original.getId(),
                "Nome Atualizado"
        );

        dao.update(atualizado);

        Cargo encontrado = dao.findById(original.getId());

        assertNotNull(encontrado);
        assertEquals("Nome Atualizado", encontrado.getNome());
    }

    // DELETE BY ID

    @Test
    @DisplayName("Deve excluir cargo pelo ID")
    void deveExcluirCargoPorId() {
        Cargo cargo = criarCargoValido();
        dao.insert(cargo);

        dao.deleteById(cargo.getId());

        Cargo encontrado = dao.findById(cargo.getId());

        assertNull(encontrado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao excluir cargo inexistente")
    void deveLancarExcecaoAoExcluirCargoInexistente() {
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> dao.deleteById(999L)
        );

        assertEquals(
                "Nenhum registro encontrado para excluir. ID: 999",
                exception.getMessage()
        );
    }

    private Cargo criarCargoValido() {
        return criarCargoValido(
                "Assistente"
        );
    }

    private Cargo criarCargoValido(
            String nome
    ) {
        return new Cargo(
                null,
                nome
        );
    }
}
