package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.model.Funcao;
import com.jeffersongomes.gestaoponto.model.Funcao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class FuncaoDAOTest extends BaseDAOTest {

    private FuncaoDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS funcao (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL UNIQUE
                )
                """);
    }

    @BeforeEach
    void setUpDAO() {
        dao = new FuncaoDAO(databaseConnection);
    }

    // INSERT

    @Test
    @DisplayName("Deve inserir funcao")
    void deveInserirFuncao() {
        Funcao funcao = criarFuncaoValida();

        dao.insert(funcao);

        assertNotNull(funcao.getId());
        assertTrue(funcao.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados do funções")
    void devePersistirDadosDoFuncao() {
        Funcao funcao = criarFuncaoValida();

        dao.insert(funcao);

        Funcao encontrado = dao.findById(funcao.getId());

        assertNotNull(encontrado);
        assertEquals(funcao.getNome(), encontrado.getNome());
    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar funções pelo ID")
    void deveBuscarFuncaoPorId() {
        Funcao funcao = criarFuncaoValida();
        dao.insert(funcao);

        Funcao encontrado = dao.findById(funcao.getId());

        assertNotNull(encontrado);
        assertEquals(funcao.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("Deve retornar null para funções inexistente")
    void deveRetornarNullParaFuncaoInexistente() {
        Funcao encontrado = dao.findById(999L);

        assertNull(encontrado);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todas as funções")
    void deveRetornarTodosFuncaos() {
        Funcao primeiro = criarFuncaoValida();
        Funcao segundo = criarFuncaoValida(
                "Assessor"
        );

        dao.insert(primeiro);
        dao.insert(segundo);

        List<Funcao> funcoes = dao.findAll();

        assertEquals(2, funcoes.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver funções")
    void deveRetornarListaVazia() {
        List<Funcao> funcoes = dao.findAll();

        assertNotNull(funcoes);
        assertTrue(funcoes.isEmpty());
    }

    // UPDATE

    @Test
    @DisplayName("Deve atualizar funções")
    void deveAtualizarFuncao() {
        Funcao original = criarFuncaoValida();
        dao.insert(original);

        Funcao atualizado = new Funcao(
                original.getId(),
                "Nome Atualizado"
        );

        dao.update(atualizado);

        Funcao encontrado = dao.findById(original.getId());

        assertNotNull(encontrado);
        assertEquals("Nome Atualizado", encontrado.getNome());
    }

    // DELETE BY ID

    @Test
    @DisplayName("Deve excluir função pelo ID")
    void deveExcluirFuncaoPorId() {
        Funcao funcao = criarFuncaoValida();
        dao.insert(funcao);

        dao.deleteById(funcao.getId());

        Funcao encontrada = dao.findById(funcao.getId());

        assertNull(encontrada);
    }

    @Test
    @DisplayName("Deve lançar exceção ao excluir função inexistente")
    void deveLancarExcecaoAoExcluirFuncaoInexistente() {
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> dao.deleteById(999L)
        );

        assertEquals(
                "Nenhum registro encontrado para excluir. ID: 999",
                exception.getMessage()
        );
    }

    private Funcao criarFuncaoValida() {
        return criarFuncaoValida(
                "Assistente"
        );
    }

    private Funcao criarFuncaoValida(
            String nome
    ) {
        return new Funcao(
                null,
                nome
        );
    }
}
