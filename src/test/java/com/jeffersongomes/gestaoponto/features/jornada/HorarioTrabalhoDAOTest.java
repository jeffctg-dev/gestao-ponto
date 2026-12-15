//package com.jeffersongomes.gestaoponto.dao;
//
//import com.jeffersongomes.gestaoponto.features.jornada.HorarioTrabalho;
//import com.jeffersongomes.gestaoponto.features.jornada.PeriodoHorario;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//
//import java.sql.Connection;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Statement;
//import java.time.DayOfWeek;
//import java.time.LocalTime;
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//
//public class HorarioTrabalhoDAOTest extends BaseDAOTest {
//
//    private HorarioTrabalhoDAO dao;
//    private PeriodoHorarioDAO periodoHorarioDAO;
//
//    @Override
//    protected void criarTabelas() throws SQLException {
//
//        executarSQL("""
//                CREATE TABLE IF NOT EXISTS funcionario (
//                    id INTEGER PRIMARY KEY AUTOINCREMENT
//                )
//                """);
//
//        executarSQL("""
//                CREATE TABLE IF NOT EXISTS horario_trabalho (
//                    id INTEGER PRIMARY KEY AUTOINCREMENT,
//                    dia_semana TEXT NOT NULL,
//                    funcionario_id INTEGER NOT NULL,
//                    FOREIGN KEY (funcionario_id)
//                        REFERENCES funcionario(id),
//                    UNIQUE (funcionario_id, dia_semana)
//                )
//                """);
//
//        executarSQL("""
//                CREATE TABLE IF NOT EXISTS periodo_horario (
//                    id INTEGER PRIMARY KEY AUTOINCREMENT,
//                    horario_trabalho_id INTEGER NOT NULL,
//                    ordem INTEGER NOT NULL,
//                    entrada TEXT NOT NULL,
//                    saida TEXT NOT NULL,
//                    FOREIGN KEY (horario_trabalho_id)
//                        REFERENCES horario_trabalho(id) ON DELETE CASCADE,
//                    UNIQUE (horario_trabalho_id, ordem)
//                )
//                """);
//    }
//
//    @BeforeEach
//    void setUpDAO() throws SQLException {
//        periodoHorarioDAO = new PeriodoHorarioDAO(databaseConnection);
//        dao = new HorarioTrabalhoDAO(
//                databaseConnection,
//                periodoHorarioDAO
//        );
//
//        executarSQL("INSERT INTO funcionario (id) VALUES (1)");
//        executarSQL("INSERT INTO funcionario (id) VALUES (2)");
//    }
//
//    // SAVE ALL
//
//    @Test
//    @DisplayName("Deve salvar horários juntamente com seus períodos")
//    void deveSalvarHorariosComPeriodos() {
//
//        List<HorarioTrabalho> horarios = criarHorariosValidos(1L);
//
//        dao.saveAll(1L, horarios);
//
//        List<HorarioTrabalho> encontrados =
//                dao.findAllByFuncionario(1L);
//
//        assertEquals(2, encontrados.size());
//
//        assertNotNull(encontrados.get(0).getId());
//        assertNotNull(encontrados.get(1).getId());
//
//        assertEquals(2, encontrados.get(0).getPeriodos().size());
//        assertEquals(1, encontrados.get(1).getPeriodos().size());
//    }
//
//    @Test
//    @DisplayName("Deve substituir os horários anteriores")
//    void deveSubstituirHorariosAnteriores() {
//
//        dao.saveAll(1L, criarHorariosValidos(1L));
//
//        HorarioTrabalho novoHorario =
//                criarHorario(1L, DayOfWeek.MONDAY);
//
//        novoHorario.getPeriodos().add(
//                criarPeriodo(1, "09:00", "12:00")
//        );
//
//        dao.saveAll(1L, List.of(novoHorario));
//
//        List<HorarioTrabalho> encontrados =
//                dao.findAllByFuncionario(1L);
//
//        assertEquals(1, encontrados.size());
//        assertEquals(
//                DayOfWeek.MONDAY,
//                encontrados.getFirst().getDiaSemana()
//        );
//        assertEquals(
//                1,
//                encontrados.getFirst().getPeriodos().size()
//        );
//    }
//
//    @Test
//    @DisplayName("Deve excluir os períodos em cascata ao substituir por lista vazia")
//    void deveExcluirPeriodosEmCascata() {
//
//        dao.saveAll(1L, criarHorariosValidos(1L));
//
//        assertEquals(2, contarRegistros("horario_trabalho"));
//        assertEquals(3, contarRegistros("periodo_horario"));
//
//        dao.saveAll(1L, List.of());
//
//        assertEquals(0, contarRegistros("horario_trabalho"));
//        assertEquals(0, contarRegistros("periodo_horario"));
//    }
//
//    // FIND ALL BY FUNCIONARIO
//
//    @Test
//    @DisplayName("Deve retornar horários juntamente com seus períodos")
//    void deveBuscarHorariosComPeriodos() {
//
//        dao.saveAll(1L, criarHorariosValidos(1L));
//
//        List<HorarioTrabalho> encontrados =
//                dao.findAllByFuncionario(1L);
//
//        assertEquals(2, encontrados.size());
//
//        HorarioTrabalho segunda = encontrados.getFirst();
//        HorarioTrabalho terca = encontrados.get(1);
//
//        assertEquals(DayOfWeek.MONDAY, segunda.getDiaSemana());
//        assertEquals(DayOfWeek.TUESDAY, terca.getDiaSemana());
//
//        assertEquals(2, segunda.getPeriodos().size());
//        assertEquals(1, terca.getPeriodos().size());
//
//        assertEquals(
//                LocalTime.of(8, 0),
//                segunda.getPeriodos().getFirst().getEntrada()
//        );
//
//        assertEquals(
//                LocalTime.of(13, 0),
//                segunda.getPeriodos().get(1).getEntrada()
//        );
//    }
//
//    @Test
//    @DisplayName("Deve retornar lista vazia quando funcionário não possuir horários")
//    void deveRetornarListaVaziaQuandoNaoHouverHorarios() {
//
//        List<HorarioTrabalho> encontrados =
//                dao.findAllByFuncionario(1L);
//
//        assertNotNull(encontrados);
//        assertTrue(encontrados.isEmpty());
//    }
//
//    @Test
//    @DisplayName("Não deve retornar horários de outros funcionários")
//    void deveRetornarSomenteHorariosDoFuncionario() {
//
//        dao.saveAll(1L, criarHorariosValidos(1L));
//        dao.saveAll(2L, criarHorariosValidos(2L));
//
//        List<HorarioTrabalho> encontrados =
//                dao.findAllByFuncionario(1L);
//
//        assertEquals(2, encontrados.size());
//
//        assertTrue(encontrados.stream()
//                .allMatch(h -> h.getFuncionarioId().equals(1L)));
//    }
//
//    // TRANSACTION
//
//    @Test
//    @DisplayName("Deve desfazer a operação se a inserção dos períodos falhar")
//    void deveExecutarRollbackQuandoInsercaoDePeriodosFalhar() throws SQLException {
//
//        dao.saveAll(1L, criarHorariosValidos(1L));
//
//        executarSQL("""
//                CREATE TRIGGER falhar_insercao_periodo
//                BEFORE INSERT ON periodo_horario
//                BEGIN
//                    SELECT RAISE(ABORT, 'Falha proposital no teste');
//                END
//                """);
//
//        assertThrows(
//                RuntimeException.class,
//                () -> dao.saveAll(1L, criarHorariosValidos(1L))
//        );
//
//        assertEquals(2, contarRegistros("horario_trabalho"));
//        assertEquals(3, contarRegistros("periodo_horario"));
//    }
//
//    // HELPERS
//
//    private List<HorarioTrabalho> criarHorariosValidos(
//            Long funcionarioId) {
//
//        HorarioTrabalho segunda =
//                criarHorario(funcionarioId, DayOfWeek.MONDAY);
//
//        segunda.getPeriodos().add(
//                criarPeriodo(1, "08:00", "12:00")
//        );
//
//        segunda.getPeriodos().add(
//                criarPeriodo(2, "13:00", "17:00")
//        );
//
//        HorarioTrabalho terca =
//                criarHorario(funcionarioId, DayOfWeek.TUESDAY);
//
//        terca.getPeriodos().add(
//                criarPeriodo(1, "08:00", "12:00")
//        );
//
//        return List.of(segunda, terca);
//    }
//
//    private HorarioTrabalho criarHorario(
//            Long funcionarioId,
//            DayOfWeek diaSemana) {
//
//        return new HorarioTrabalho(
//                null,
//                diaSemana,
//                funcionarioId,
//                null,
//                null,
//                new ArrayList<>()
//        );
//    }
//
//    private PeriodoHorario criarPeriodo(
//            Integer ordem,
//            String entrada,
//            String saida) {
//
//        return new PeriodoHorario(
//                null,
//                null,
//                ordem,
//                LocalTime.parse(entrada),
//                LocalTime.parse(saida)
//        );
//    }
//
//    private int contarRegistros(String tabela) {
//
//        String sql = "SELECT COUNT(*) FROM " + tabela;
//
//        try (Connection conn = databaseConnection.getConnection();
//             Statement stmt = conn.createStatement();
//             ResultSet rs = stmt.executeQuery(sql)) {
//
//            return rs.getInt(1);
//
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//    }
//}
