package com.reto.cuentas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.reto.cuentas.domain.TipoCuenta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** DTOs del reporte "Estado de cuenta" (F4). */
public final class ReporteDtos {

    private ReporteDtos() {
    }

    public record EstadoCuentaResponse(
            String clienteId,
            String cliente,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            BigDecimal totalCreditos,
            BigDecimal totalDebitos,
            /* Cuentas asociadas con sus respectivos saldos */
            List<CuentaReporte> cuentas,
            /* Detalle de movimientos (mismo formato del ejemplo del enunciado) */
            List<MovimientoReporte> movimientos
    ) {
    }

    public record CuentaReporte(
            String numeroCuenta,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            Boolean estado,
            BigDecimal totalCreditos,
            BigDecimal totalDebitos
    ) {
    }

    public record MovimientoReporte(
            @JsonFormat(pattern = "dd/MM/yyyy") LocalDate fecha,
            String cliente,
            String numeroCuenta,
            TipoCuenta tipo,
            BigDecimal saldoInicial,
            Boolean estado,
            BigDecimal movimiento,
            BigDecimal saldoDisponible
    ) {
    }
}
