package com.reto.cuentas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento", indexes = @Index(
        name = "idx_movimiento_cuenta_fecha",
        columnList = "cuenta_id, fecha DESC, id DESC"
))
@Getter
@Setter
@NoArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private TipoMovimiento tipoMovimiento;

    /** Valor con signo: positivo depósito, negativo retiro. */
    @Column(name = "valor", nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    /** Saldo de la cuenta inmediatamente después del movimiento. */
    @Column(name = "saldo", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    /** Registra un movimiento aplicándolo sobre la cuenta (actualiza su saldo). */
    public static Movimiento registrar(Cuenta cuenta, BigDecimal valor, LocalDateTime fecha) {
        BigDecimal saldoResultante = cuenta.aplicarMovimiento(valor);
        Movimiento m = new Movimiento();
        m.cuenta = cuenta;
        m.valor = valor;
        m.tipoMovimiento = TipoMovimiento.deValor(valor);
        m.saldo = saldoResultante;
        m.fecha = fecha == null ? LocalDateTime.now() : fecha;
        return m;
    }

    /** Cambia el valor (solo permitido sobre el último movimiento de la cuenta). */
    public void corregirValor(BigDecimal nuevoValor) {
        cuenta.revertirMovimiento(valor);
        this.saldo = cuenta.aplicarMovimiento(nuevoValor);
        this.valor = nuevoValor;
        this.tipoMovimiento = TipoMovimiento.deValor(nuevoValor);
    }
}
