package com.jeffersongomes.gestaoponto.dao;

import com.jeffersongomes.gestaoponto.enums.RegimeTrabalho;
import com.jeffersongomes.gestaoponto.model.Funcionario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes do FuncionarioDAO")
class FuncionarioDAOTest extends BaseDAOTest {

    private FuncionarioDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS funcionario (
                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                     cpf TEXT NOT NULL,
                     nome TEXT NOT NULL,
                     nome_social TEXT,
                     data_nascimento TEXT NOT NULL,
                     id_ponto TEXT NOT NULL UNIQUE
                 );
                """);
    }

    @BeforeEach
    void setUpDAO() {
        dao = new FuncionarioDAO(databaseConnection);
    }

    // INSERT

    @Test
    @DisplayName("Deve inserir funcionário")
    void deveInserirFuncionario() {
        Funcionario funcionario = criarFuncionarioValido();

        dao.insert(funcionario);

        assertNotNull(funcionario.getId());
        assertTrue(funcionario.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados do funcionário")
    void devePersistirDadosDoFuncionario() {
        Funcionario funcionario = criarFuncionarioValido();

        dao.insert(funcionario);

        Funcionario encontrado = dao.findById(funcionario.getId());

        assertNotNull(encontrado);
        assertEquals(funcionario.getCpf(), encontrado.getCpf());
        assertEquals(funcionario.getNome(), encontrado.getNome());
        assertEquals(funcionario.getNomeSocial(), encontrado.getNomeSocial());
        assertEquals(
                funcionario.getDataNascimento(),
                encontrado.getDataNascimento()
        );
        assertEquals(funcionario.getIdPonto(), encontrado.getIdPonto());
    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar funcionário pelo ID")
    void deveBuscarFuncionarioPorId() {
        Funcionario funcionario = criarFuncionarioValido();
        dao.insert(funcionario);

        Funcionario encontrado = dao.findById(funcionario.getId());

        assertNotNull(encontrado);
        assertEquals(funcionario.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("Deve retornar null para funcionário inexistente")
    void deveRetornarNullParaFuncionarioInexistente() {
        Funcionario encontrado = dao.findById(999L);

        assertNull(encontrado);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todos os funcionários")
    void deveRetornarTodosFuncionarios() {
        Funcionario primeiro = criarFuncionarioValido();
        Funcionario segundo = criarFuncionarioValido(
                "98765432100",
                "Maria Silva",
                "Silva Maria",
                LocalDate.of(2010, 2, 15),
                "987654321"
                );

        dao.insert(primeiro);
        dao.insert(segundo);

        List<Funcionario> funcionarios = dao.findAll();

        assertEquals(2, funcionarios.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver funcionários")
    void deveRetornarListaVazia() {
        List<Funcionario> funcionarios = dao.findAll();

        assertNotNull(funcionarios);
        assertTrue(funcionarios.isEmpty());
    }

    // UPDATE

    @Test
    @DisplayName("Deve atualizar funcionário")
    void deveAtualizarFuncionario() {
        Funcionario original = criarFuncionarioValido();
        dao.insert(original);

        Funcionario atualizado = new Funcionario(
                original.getId(),
                "01234567890",
                "Nome Atualizado",
                "Nome Social Atualizado",
                LocalDate.of(2000, 1, 1),
                "12345678"
        );

        dao.update(atualizado);

        Funcionario encontrado = dao.findById(original.getId());

        assertNotNull(encontrado);
        assertEquals("01234567890", encontrado.getCpf());
        assertEquals("Nome Atualizado", encontrado.getNome());
        assertEquals("Nome Social Atualizado", encontrado.getNomeSocial());
        assertEquals(LocalDate.of(2000, 1, 1), encontrado.getDataNascimento());
        assertEquals("12345678", encontrado.getIdPonto());

    }

    // INATIVAÇÃO

    // Implementar quando o método de inativação estiver definido no DAO.

    private Funcionario criarFuncionarioValido() {
        return criarFuncionarioValido(
                "12345678900",
                "Jefferson Gomes",
                null,
                LocalDate.of(1993, 8, 13),
                "98013174"
        );
    }

    private Funcionario criarFuncionarioValido(
            String cpf,
            String nome,
            String nomeSocial,
            LocalDate dataNascimento,
            String idPonto
    ) {
        return new Funcionario(
                null,
                cpf,
                nome,
                nomeSocial,
                dataNascimento,
                idPonto
        );
    }
}
