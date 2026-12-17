package com.reto.cuentas.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

public enum TipoMovimiento {
    DEPOSITO, RETIRO;

    @JsonCreator
    public static TipoMovimiento from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return switch (v) {
            case "DEPOSITO", "CREDITO" -> DEPOSITO;
            case "RETIRO", "DEBITO" -> RETIRO;
            default -> throw new IllegalArgumentException("Tipo de movimiento no válido: " + value);
        };
    }

    public static TipoMovimiento deValor(BigDecimal valor) {
        return valor.signum() < 0 ? RETIRO : DEPOSITO;
    }
}
