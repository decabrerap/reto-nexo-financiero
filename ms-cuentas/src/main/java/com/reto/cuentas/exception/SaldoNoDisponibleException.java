package com.reto.cuentas.exception;

/** F3: el movimiento dejaría la cuenta con saldo negativo. Se traduce a HTTP 422. */
public class SaldoNoDisponibleException extends RuntimeException {

    public static final String MENSAJE = "Saldo no disponible";

    public SaldoNoDisponibleException() {
        super(MENSAJE);
    }
}
