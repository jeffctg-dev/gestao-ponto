
package com.jeffersongomes.gestaoponto.features.funcionario;

import com.jeffersongomes.gestaoponto.BaseServiceTest;
import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FuncionarioServiceTest
        extends BaseServiceTest<Funcionario, FuncionarioDAO> {

    @Override
    protected FuncionarioDAO criarDaoMock() {
        return mock(FuncionarioDAO.class);
    }

    @Override
    protected BaseService<Funcionario> criarService(
            FuncionarioDAO dao,
            Validator<Funcionario> validator) {

        return new FuncionarioService(dao, validator);
    }

    @Override
    protected Funcionario criarEntidade() {

        return new Funcionario(
                1L,
                "12345678900",
                "João da Silva",
                null,
                LocalDate.of(1990, 5, 15),
                "PONTO001"
        );
    }


    @Test
    void deveBuscarIdsDosFuncionariosPorPontoIds() {

        Funcionario funcionario1 = criarEntidade();

        Funcionario funcionario2 = new Funcionario(
                2L,
                "98765432100",
                "Maria Souza",
                null,
                LocalDate.of(1985, 8, 20),
                "PONTO002"
        );

        when(dao.findAll()).thenReturn(
                List.of(funcionario1, funcionario2)
        );

        Map<String, Long> resultado =
                ((FuncionarioService) service)
                        .buscarTodosFuncionariosIdsPorPontoIds();

        assertEquals(2, resultado.size());
        assertEquals(1L, resultado.get("PONTO001"));
        assertEquals(2L, resultado.get("PONTO002"));

        verify(dao).findAll();
    }


    @Test
    void deveRetornarMapaVazioQuandoNaoExistiremFuncionarios() {

        when(dao.findAll()).thenReturn(List.of());

        Map<String, Long> resultado =
                ((FuncionarioService) service)
                        .buscarTodosFuncionariosIdsPorPontoIds();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(dao).findAll();
    }


    @Test
    void deveMapearTodosOsFuncionariosQuandoExistiremVariosRegistros() {

        Funcionario funcionario1 = criarEntidade();

        Funcionario funcionario2 = new Funcionario(
                2L,
                "98765432100",
                "Maria Souza",
                null,
                LocalDate.of(1985, 8, 20),

                "PONTO002"
        );

        Funcionario funcionario3 = new Funcionario(
                3L,
                "11122233344",
                "Carlos Oliveira",
                null,
                LocalDate.of(1992, 2, 10),
                "PONTO003"
        );

        when(dao.findAll()).thenReturn(
                List.of(funcionario1, funcionario2, funcionario3)
        );

        Map<String, Long> resultado =
                ((FuncionarioService) service)
                        .buscarTodosFuncionariosIdsPorPontoIds();

        assertEquals(3, resultado.size());
        assertEquals(1L, resultado.get("PONTO001"));
        assertEquals(2L, resultado.get("PONTO002"));
        assertEquals(3L, resultado.get("PONTO003"));

        verify(dao).findAll();
    }
}
