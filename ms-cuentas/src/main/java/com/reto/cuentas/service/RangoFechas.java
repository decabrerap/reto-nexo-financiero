package com.reto.cuentas.service;

import com.reto.cuentas.exception.BadRequestException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Rango de fechas inclusivo recibido como "inicio,fin" en el query param fecha.
 * Formatos aceptados: yyyy-MM-dd (ISO) o d/M/yyyy (como el ejemplo del enunciado).
 */
public record RangoFechas(LocalDate inicio, LocalDate fin) {

    private static final List<DateTimeFormatter> FORMATOS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("d/M/yyyy"));

    public static RangoFechas parse(String valor, int maxDias) {
        if (valor == null || valor.isBlank()) {
            throw new BadRequestException("El parámetro fecha es obligatorio con formato inicio,fin (ej. 2022-02-01,2022-02-10)");
        }
        String[] partes = valor.split(",");
        if (partes.length != 2) {
            throw new BadRequestException("El parámetro fecha debe tener el formato inicio,fin (ej. 2022-02-01,2022-02-10)");
        }
        LocalDate inicio = parseFecha(partes[0].trim());
        LocalDate fin = parseFecha(partes[1].trim());
        if (inicio.isAfter(fin)) {
            throw new BadRequestException("La fecha inicial no puede ser posterior a la fecha final");
        }
        if (ChronoUnit.DAYS.between(inicio, fin) > maxDias) {
            throw new BadRequestException("El rango de fechas no puede superar " + maxDias + " días");
        }
        return new RangoFechas(inicio, fin);
    }

    private static LocalDate parseFecha(String texto) {
        for (DateTimeFormatter f : FORMATOS) {
            try {
                return LocalDate.parse(texto, f);
            } catch (DateTimeParseException ignored) {
                // se intenta con el siguiente formato
            }
        }
        throw new BadRequestException("Fecha no válida: '" + texto + "'. Use yyyy-MM-dd o dd/MM/yyyy");
    }

    public LocalDateTime desde() {
        return inicio.atStartOfDay();
    }

    /** Límite superior exclusivo: incluye todo el día final. */
    public LocalDateTime hastaExclusivo() {
        return fin.plusDays(1).atStartOfDay();
    }
}
