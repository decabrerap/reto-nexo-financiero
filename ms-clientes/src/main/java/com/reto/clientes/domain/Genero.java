package com.reto.clientes.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.text.Normalizer;
import java.util.Locale;

public enum Genero {
    MASCULINO, FEMENINO, OTRO;

    /** Acepta "M", "F", "Masculino", "femenino", etc. */
    @JsonCreator
    public static Genero from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        return switch (v) {
            case "M", "MASCULINO" -> MASCULINO;
            case "F", "FEMENINO" -> FEMENINO;
            case "O", "OTRO" -> OTRO;
            default -> throw new IllegalArgumentException("Género no válido: " + value);
        };
    }
}
