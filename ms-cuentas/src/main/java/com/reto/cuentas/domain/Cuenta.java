package com.reto.cuentas.domain;

import com.reto.cuentas.exception.BusinessException;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cuenta")
@Getter
@Setter
@NoArgsConstructor
public class Cuenta extends EntidadAuditable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_cuenta", nullable = false, unique = true, length = 20)
    private String numeroCuenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cuenta", nullable = false, length = 20)
    private TipoCuenta tipoCuenta;

    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    /** Saldo actual; se actualiza con cada movimiento (F2). */
    @Column(name = "saldo_disponible", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoDisponible;

    @Column(name = "estado", nullable = false)
    private Boolean estado = Boolean.TRUE;

    /** clienteId de negocio del ms-clientes (no hay FK entre microservicios). */
    @Column(name = "cliente_id", nullable = false, length = 50)
    private String clienteId;

    /** Bloqueo optimista como segunda línea de defensa ante concurrencia. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public static Cuenta abrir(String numeroCuenta, TipoCuenta tipo, BigDecimal saldoInicial, Boolean estado, String clienteId) {
        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new BusinessException("El saldo inicial no puede ser negativo");
        }
        Cuenta c = new Cuenta();
        c.numeroCuenta = numeroCuenta;
        c.tipoCuenta = tipo;
        c.saldoInicial = saldoInicial;
        c.saldoDisponible = saldoInicial;
        c.estado = estado == null ? Boolean.TRUE : estado;
        c.clienteId = clienteId;
        return c;
    }

    public boolean estaActiva() {
        return Boolean.TRUE.equals(estado);
    }

    /**
     * Aplica un movimiento (positivo = depósito, negativo = retiro) y devuelve el nuevo saldo.
     * F3: si el saldo resultante es negativo se lanza "Saldo no disponible".
     */
    public BigDecimal aplicarMovimiento(BigDecimal valor) {
        if (!estaActiva()) {
            throw new BusinessException("La cuenta " + numeroCuenta + " está inactiva");
        }
        if (valor == null || valor.signum() == 0) {
            throw new BusinessException("El valor del movimiento debe ser distinto de cero");
        }
        BigDecimal nuevoSaldo = saldoDisponible.add(valor);
        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        saldoDisponible = nuevoSaldo;
        return nuevoSaldo;
    }

    /** Revierte el efecto de un movimiento previamente aplicado. */
    public BigDecimal revertirMovimiento(BigDecimal valor) {
        BigDecimal nuevoSaldo = saldoDisponible.subtract(valor);
        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        saldoDisponible = nuevoSaldo;
        return nuevoSaldo;
    }
}
