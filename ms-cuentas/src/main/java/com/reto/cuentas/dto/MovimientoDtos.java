package com.reto.cuentas.dto;

import com.reto.cuentas.domain.TipoMovimiento;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTOs del recurso /movimientos. */
public final class MovimientoDtos {

    private MovimientoDtos() {
    }

    /**
     * El valor puede venir con signo (positivo = depósito, negativo = retiro).
     * Si además se envía tipoMovimiento, este manda sobre el signo:
     * {"tipoMovimiento":"RETIRO","valor":575} equivale a {"valor":-575}.
     * fecha es opcional (por defecto: ahora); permite cargar movimientos históricos.
     */
    public record MovimientoRequest(
            @NotBlank(message = "El número de cuenta es obligatorio")
            String numeroCuenta,

            TipoMovimiento tipoMovimiento,

            @NotNull(message = "El valor es obligatorio")
            @Digits(integer = 13, fraction = 2, message = "El valor admite máximo 2 decimales")
            BigDecimal valor,

            @PastOrPresent(message = "La fecha no puede ser futura")
            LocalDateTime fecha
    ) {
    }

    /** PUT: corrige el valor del último movimiento de una cuenta. */
    public record MovimientoUpdateRequest(
            TipoMovimiento tipoMovimiento,

            @NotNull(message = "El valor es obligatorio")
            @Digits(integer = 13, fraction = 2, message = "El valor admite máximo 2 decimales")
            BigDecimal valor
    ) {
    }

    public record MovimientoResponse(
            Long id,
            LocalDateTime fecha,
            String numeroCuenta,
            TipoMovimiento tipoMovimiento,
            BigDecimal valor,
            BigDecimal saldo,
            String descripcion
    ) {
    }
}
