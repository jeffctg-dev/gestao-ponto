package com.jeffersongomes.gestaoponto.shared.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.jeffersongomes.gestaoponto.features.folha.DiaFolhaPontoDTO;
import com.jeffersongomes.gestaoponto.features.folha.PeriodoHorarioFolhaDTO;
import com.jeffersongomes.gestaoponto.features.folha.FolhaPonto;
import com.jeffersongomes.gestaoponto.features.funcionario.VinculoCargo;
import com.jeffersongomes.gestaoponto.shared.util.JsonManager;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
class JsonManagerTest {

    @Test
    void deveSerializarLocalDate() {
        LocalDate data = LocalDate.of(2026, 12, 8);

        String json = JsonManager.serializar(data);

        assertEquals("\"2026-12-08\"", json);
    }

    @Test
    void deveSerializarLocalTime() {
        LocalTime hora = LocalTime.of(8, 30);

        String json = JsonManager.serializar(hora);

        assertEquals("\"08:30\"", json);
    }

    @Test
    void deveSerializarEnum() {
        VinculoCargo.RegimeContratacao regime = VinculoCargo.RegimeContratacao.CONCURSADO_EFETIVO;

        String json = JsonManager.serializar(regime);

        assertEquals("\"CONCURSADO_EFETIVO\"", json);
    }

    @Test
    void deveDesserializarLocalDate() {
        LocalDate data = JsonManager.desserializar(
                "\"2026-12-08\"",
                LocalDate.class
        );

        assertEquals(LocalDate.of(2026, 12, 8), data);
    }

    @Test
    void deveDesserializarLocalTime() {
        LocalTime hora = JsonManager.desserializar(
                "\"08:30\"",
                LocalTime.class
        );

        assertEquals(LocalTime.of(8, 30), hora);
    }

    @Test
    void deveDesserializarEnum() {
        VinculoCargo.RegimeContratacao regime = JsonManager.desserializar(
                "\"CONCURSADO_EFETIVO\"",
                VinculoCargo.RegimeContratacao.class
        );

        assertEquals(VinculoCargo.RegimeContratacao.CONCURSADO_EFETIVO, regime);
    }

    @Test
    void deveSerializarEDesserializarListaDeStrings() {
        List<String> original = List.of("08:00", "12:00", "13:00", "17:00");

        String json = JsonManager.serializar(original);

        List<String> recuperado = JsonManager.desserializar(
                json,
                new TypeReference<List<String>>() {}
        );

        assertEquals(original, recuperado);
    }

    @Test
    void deveSerializarEDesserializarDiaFolhaPonto() {

        DiaFolhaPontoDTO original = new DiaFolhaPontoDTO(
                LocalDate.of(2026, 12, 8),
                DayOfWeek.TUESDAY,
                1L,
                2L,
                "12345",
                VinculoCargo.RegimeContratacao.CONCURSADO_EFETIVO,
                "Técnico Administrativo",
                "Secretário Escolar",
                List.of(
                        new PeriodoHorarioFolhaDTO(
                                LocalTime.of(8, 0),
                                LocalTime.of(12, 0)
                        ),
                        new PeriodoHorarioFolhaDTO(
                                LocalTime.of(13, 0),
                                LocalTime.of(17, 0)
                        )
                ),
                List.of(
                        LocalTime.of(8, 2),
                        LocalTime.of(12, 1),
                        LocalTime.of(13, 0),
                        LocalTime.of(17, 5)
                ),
                480,
                484,
                4,
                0,
                0,
                FolhaPonto.SituacaoDia.NORMAL
        );

        String json = JsonManager.serializar(original);

        DiaFolhaPontoDTO recuperado = JsonManager.desserializar(
                json,
                DiaFolhaPontoDTO.class
        );

        assertEquals(original, recuperado);
    }

    // TODO: criarDiasDeTeste() seria apenas um método auxiliar que monta os dados do teste.
//    @Test
//    void deveSerializarEDesserializarListaDeDias() {
//
//        List<DiaFolhaPontoDTO> original = criarDiasDeTeste();
//
//        String json = JsonManager.serializar(original);
//
//        List<DiaFolhaPontoDTO> recuperado = JsonManager.desserializar(
//                json,
//                new TypeReference<List<DiaFolhaPontoDTO>>() {}
//        );
//
//        assertEquals(original, recuperado);
//    }

}