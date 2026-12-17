package com.reto.clientes.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.List;

/** Formato único de error para todas las respuestas no exitosas del API. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public static ErrorResponse of(int status, String error, String message, String path, List<String> details) {
        return new ErrorResponse(OffsetDateTime.now(), status, error, message, path, details);
    }
}
