package com.reto.cuentas.exception;

/** Parámetros de entrada inválidos (p.ej. rango de fechas). Se traduce a HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
