package com.jeffersongomes.gestaoponto.shared.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class JsonManager {

    private static final ObjectMapper OBJECT_MAPPER = criarObjectMapper();

    private JsonManager() {
    }

    private static ObjectMapper criarObjectMapper() {
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

        javaTimeModule.addSerializer(
                LocalTime.class,
                new LocalTimeSerializer(formatoHora)
        );

        javaTimeModule.addDeserializer(
                LocalTime.class,
                new LocalTimeDeserializer(formatoHora)
        );

        return new ObjectMapper()
                .registerModule(javaTimeModule)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static String serializar(Object objeto) {
        Objects.requireNonNull(objeto, "O objeto não pode ser nulo.");

        try {
            return OBJECT_MAPPER.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao serializar objeto para JSON.", e);
        }
    }

    public static <T> T desserializar(String json, Class<T> tipo) {
        Objects.requireNonNull(json, "O JSON não pode ser nulo.");
        Objects.requireNonNull(tipo, "O tipo não pode ser nulo.");

        try {
            return OBJECT_MAPPER.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao desserializar JSON.", e);
        }
    }

    public static <T> T desserializar(
            String json,
            TypeReference<T> tipo) {

        Objects.requireNonNull(json, "O JSON não pode ser nulo.");
        Objects.requireNonNull(tipo, "O tipo não pode ser nulo.");

        try {
            return OBJECT_MAPPER.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao desserializar JSON.", e);
        }
    }
}
