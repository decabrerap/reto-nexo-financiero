package com.reto.cuentas.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum TipoCuenta {
    AHORROS, CORRIENTE;

    /** Tolerante a las variantes del enunciado: "Ahorro", "Ahorros", "corriente"... */
    @JsonCreator
    public static TipoCuenta from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "AHORRO", "AHORROS" -> AHORROS;
            case "CORRIENTE" -> CORRIENTE;
            default -> throw new IllegalArgumentException("Tipo de cuenta no válido: " + value);
        };
    }
}
