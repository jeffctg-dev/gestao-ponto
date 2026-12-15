package com.jeffersongomes.gestaoponto.features.calendario;

import com.jeffersongomes.gestaoponto.BaseDAOTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class DataEspecialDAOTest extends BaseDAOTest {

    private DataEspecialDAO dao;

    @Override
    protected void criarTabelas() throws SQLException {
        executarSQL("""
                CREATE TABLE IF NOT EXISTS data_especial (
                     id INTEGER PRIMARY KEY AUTOINCREMENT,
                     data TEXT NOT NULL UNIQUE,
                     descricao TEXT NOT NULL,
                     tipo TEXT NOT NULL,
                     repetir_anualmente BOOLEAN NOT NULL
                 );
                """);
    }

    @BeforeEach
    void setUpDAO() {
        dao = new DataEspecialDAO(databaseConnection);
    }

    // INSERT

    @Test
    @DisplayName("Deve inserir data especial")
    void deveInserirDataEspecial() {
        DataEspecial data = criarDataEspecialValida();

        dao.insert(data);

        assertNotNull(data.getId());
        assertTrue(data.getId() > 0);
    }

    @Test
    @DisplayName("Deve persistir corretamente os dados da data especial")
    void devePersistirDadosDaDataEspecial() {
        DataEspecial data = criarDataEspecialValida();

        dao.insert(data);

        DataEspecial encontrada = dao.findById(data.getId());

        assertNotNull(encontrada);
        assertEquals(data.getData(), encontrada.getData());
        assertEquals(data.getDescricao(), encontrada.getDescricao());
        assertEquals(data.getTipo(), encontrada.getTipo());
        assertTrue(data.isRepetirAnualmente(), String.valueOf(encontrada.isRepetirAnualmente()));
    }

    // FIND BY ID

    @Test
    @DisplayName("Deve buscar data especial pelo ID")
    void deveBuscarDataEspecialPorId() {
        DataEspecial data = criarDataEspecialValida();
        dao.insert(data);

        DataEspecial encontrada = dao.findById(data.getId());

        assertNotNull(encontrada);
        assertEquals(data.getId(), encontrada.getId());
    }

    @Test
    @DisplayName("Deve retornar null para data especial inexistente")
    void deveRetornarNullParaDataEspecialInexistente() {
        DataEspecial encontrada = dao.findById(999L);

        assertNull(encontrada);
    }

    // FIND ALL

    @Test
    @DisplayName("Deve retornar todas as datas especiais")
    void deveRetornarTodosDataEspecials() {
        DataEspecial primeiro = criarDataEspecialValida();
        DataEspecial segundo = criarDataEspecialValida(
                LocalDate.of(2000,11,23),
                "Dia de Ação de Graças",
                DataEspecial.DataEspecialTipo.PONTO_FACULTATIVO,
                false
        );

        dao.insert(primeiro);
        dao.insert(segundo);

        List<DataEspecial> datas = dao.findAll();

        assertEquals(2, datas.size());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver datas especiais")
    void deveRetornarListaVazia() {
        List<DataEspecial> datas = dao.findAll();

        assertNotNull(datas);
        assertTrue(datas.isEmpty());
    }

    // UPDATE

    @Test
    @DisplayName("Deve atualizar datas especiais")
    void deveAtualizarDataEspecial() {
        DataEspecial original = criarDataEspecialValida();
        dao.insert(original);

        DataEspecial atualizado = new DataEspecial(
                original.getId(),
                LocalDate.of(2010,12,31),
                "Descrição atualizada",
                DataEspecial.DataEspecialTipo.FERIADO,
                false
        );

        dao.update(atualizado);

        DataEspecial encontrada = dao.findById(original.getId());

        assertNotNull(encontrada);
        assertEquals(LocalDate.of(2010,12,31), encontrada.getData());
        assertEquals("Descrição atualizada", encontrada.getDescricao());
        assertEquals(DataEspecial.DataEspecialTipo.FERIADO, encontrada.getTipo());
        assertFalse(encontrada.isRepetirAnualmente());

    }

    // DELETE BY ID

    @Test
    @DisplayName("Deve excluir data pelo ID")
    void deveExcluirDataEspecialPorId() {
        DataEspecial data = criarDataEspecialValida();
        dao.insert(data);

        dao.deleteById(data.getId());

        DataEspecial encontrada = dao.findById(data.getId());

        assertNull(encontrada);
    }

    @Test
    @DisplayName("Deve lançar exceção ao excluir data inexistente")
    void deveLancarExcecaoAoExcluirDataEspecialInexistente() {
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> dao.deleteById(999L)
        );

        assertEquals(
                "Nenhum registro encontrado para excluir. ID: 999",
                exception.getMessage()
        );
    }

    private DataEspecial criarDataEspecialValida() {
        return criarDataEspecialValida(
                LocalDate.of(2000,1,1),
                "Feriado Universal",
                DataEspecial.DataEspecialTipo.FERIADO,
                true
        );
    }

    private DataEspecial criarDataEspecialValida(
            LocalDate data,
            String descricao,
            DataEspecial.DataEspecialTipo tipo,
            boolean repetir_anualmente
    ) {
        return new DataEspecial(
                null,
                data,
                descricao,
                tipo,
                repetir_anualmente
        );
    }
}
