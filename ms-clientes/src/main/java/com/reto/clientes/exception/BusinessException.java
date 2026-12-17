package com.reto.clientes.exception;

/** Violación de una regla de negocio (p.ej. duplicados). Se traduce a HTTP 409. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
