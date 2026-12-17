package com.reto.cuentas.dto;

import com.reto.cuentas.domain.TipoCuenta;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** DTOs del recurso /cuentas. */
public final class CuentaDtos {

    private CuentaDtos() {
    }

    public record CuentaRequest(
            @NotBlank(message = "El número de cuenta es obligatorio")
            @Pattern(regexp = "^\\d{6,20}$", message = "El número de cuenta debe tener entre 6 y 20 dígitos")
            String numeroCuenta,

            @NotNull(message = "El tipo de cuenta es obligatorio")
            TipoCuenta tipoCuenta,

            @NotNull(message = "El saldo inicial es obligatorio")
            @PositiveOrZero(message = "El saldo inicial no puede ser negativo")
            @Digits(integer = 13, fraction = 2, message = "El saldo inicial admite máximo 2 decimales")
            BigDecimal saldoInicial,

            Boolean estado,

            @NotBlank(message = "El clienteId es obligatorio")
            @Size(max = 50)
            String clienteId
    ) {
    }

    /** PUT: reemplaza los atributos editables (número, saldo y titular no cambian). */
    public record CuentaUpdateRequest(
            @NotNull(message = "El tipo de cuenta es obligatorio")
            TipoCuenta tipoCuenta,

            @NotNull(message = "El estado es obligatorio")
            Boolean estado
    ) {
    }

    /** PATCH: actualización parcial. */
    public record CuentaPatchRequest(TipoCuenta tipoCuenta, Boolean estado) {
    }

    public record CuentaResponse(
            Long id,
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            Boolean estado,
            String clienteId
    ) {
    }
}
