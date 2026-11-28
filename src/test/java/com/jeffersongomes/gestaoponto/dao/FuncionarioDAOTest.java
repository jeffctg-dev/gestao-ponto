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
                    data_nascimento TEXT,
                    matricula TEXT,
                    data_admissao TEXT,
                    regime_trabalho TEXT,
                    cargo_id INTEGER,
                    funcao_id INTEGER,
                    id_ponto TEXT,
                    ativo INTEGER
                )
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
        assertEquals(
                funcionario.getDataNascimento(),
                encontrado.getDataNascimento()
        );
        assertEquals(funcionario.getMatricula(), encontrado.getMatricula());
        assertEquals(
                funcionario.getDataAdmissao(),
                encontrado.getDataAdmissao()
        );
        assertEquals(
                funcionario.getRegimeTrabalho(),
                encontrado.getRegimeTrabalho()
        );
        assertEquals(funcionario.getCargoId(), encontrado.getCargoId());
        assertEquals(funcionario.getFuncaoId(), encontrado.getFuncaoId());
        assertEquals(funcionario.getIdPonto(), encontrado.getIdPonto());
        assertEquals(funcionario.isAtivo(), encontrado.isAtivo());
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
                "Maria Silva"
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
                original.getCpf(),
                "Nome Atualizado",
                original.getDataNascimento(),
                original.getMatricula(),
                original.getDataAdmissao(),
                original.getRegimeTrabalho(),
                original.getCargoId(),
                original.getFuncaoId(),
                original.getIdPonto(),
                original.isAtivo()
        );

        dao.update(atualizado);

        Funcionario encontrado = dao.findById(original.getId());

        assertNotNull(encontrado);
        assertEquals("Nome Atualizado", encontrado.getNome());
    }

    // INATIVAÇÃO

    // Implementar quando o método de inativação estiver definido no DAO.

    private Funcionario criarFuncionarioValido() {
        return criarFuncionarioValido(
                "12345678900",
                "Jefferson Gomes"
        );
    }

    private Funcionario criarFuncionarioValido(
            String cpf,
            String nome
    ) {
        return new Funcionario(
                null,
                cpf,
                nome,
                LocalDate.of(1990, 5, 1),
                "M123",
                LocalDate.of(2020, 1, 10),
                RegimeTrabalho.CONCURSADO_EFETIVO,
                1L,
                1L,
                "P001",
                true
        );
    }
}
