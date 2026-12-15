
package com.jeffersongomes.gestaoponto;

import com.jeffersongomes.gestaoponto.shared.database.AbstractDAO;
import com.jeffersongomes.gestaoponto.shared.service.BaseService;
import com.jeffersongomes.gestaoponto.shared.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public abstract class BaseServiceTest<T, D extends AbstractDAO<T>> {

    @Mock
    protected Validator<T> validator;

    protected D dao;
    protected BaseService<T> service;

    protected abstract D criarDaoMock();

    protected abstract BaseService<T> criarService(
            D dao,
            Validator<T> validator
    );

    protected abstract T criarEntidade();

    @BeforeEach
    void setUp() {
        dao = criarDaoMock();
        service = criarService(dao, validator);
    }


    @Test
    void deveSalvarEntidadeValidada() {

        T entidade = criarEntidade();
        T resultado = criarEntidade();

        when(dao.insert(entidade)).thenReturn(resultado);

        T salvo = service.salvar(entidade);

        assertSame(resultado, salvo);

        verify(validator).validar(entidade);
        verify(dao).insert(entidade);
    }


    @Test
    void naoDeveSalvarEntidadeInvalida() {

        T entidade = criarEntidade();

        doThrow(new IllegalArgumentException("Entidade inválida."))
                .when(validator).validar(entidade);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.salvar(entidade)
        );

        verify(validator).validar(entidade);
        verifyNoInteractions(dao);
    }


    @Test
    void deveBuscarEntidadePorId() {

        Long id = 1L;
        T entidade = criarEntidade();

        when(dao.findById(id)).thenReturn(entidade);

        T resultado = service.buscarPorId(id);

        assertSame(entidade, resultado);

        verify(dao).findById(id);
    }


    @Test
    void naoDeveBuscarEntidadeComIdNulo() {

        assertThrows(
                NullPointerException.class,
                () -> service.buscarPorId(null)
        );

        verifyNoInteractions(dao);
    }


    @Test
    void deveBuscarTodasAsEntidades() {

        List<T> entidades = List.of(criarEntidade());

        when(dao.findAll()).thenReturn(entidades);

        List<T> resultado = service.buscarTodos();

        assertEquals(entidades, resultado);

        verify(dao).findAll();
    }


    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremEntidades() {

        when(dao.findAll()).thenReturn(List.of());

        List<T> resultado = service.buscarTodos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(dao).findAll();
    }


    @Test
    void deveAtualizarEntidadeValidada() {

        T entidade = criarEntidade();

        T resultado = service.atualizar(entidade);

        assertSame(entidade, resultado);

        verify(validator).validar(entidade);
        verify(dao).update(entidade);
    }


    @Test
    void naoDeveAtualizarEntidadeInvalida() {

        T entidade = criarEntidade();

        doThrow(new IllegalArgumentException("Entidade inválida."))
                .when(validator).validar(entidade);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.atualizar(entidade)
        );

        verify(validator).validar(entidade);
        verifyNoInteractions(dao);
    }


    @Test
    void deveRemoverEntidadePorId() {

        Long id = 1L;

        assertDoesNotThrow(() -> service.remover(id));

        verify(dao).deleteById(id);
    }


    @Test
    void naoDeveRemoverEntidadeComIdNulo() {

        assertThrows(
                NullPointerException.class,
                () -> service.remover(null)
        );

        verifyNoInteractions(dao);
    }
}
