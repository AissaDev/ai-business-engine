package com.aibusinessengine.config;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebConfigObjectMapperTest {

    @Test
    void objectMapperSerializesLocalDateAsIso8601() throws Exception {
        var mapper = new WebConfig("http://localhost:5173").objectMapper();

        assertEquals("\"2026-09-29\"", mapper.writeValueAsString(LocalDate.of(2026, 9, 29)));
    }
}
