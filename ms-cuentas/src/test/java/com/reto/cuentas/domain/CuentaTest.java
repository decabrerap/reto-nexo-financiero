package com.reto.cuentas.domain;

import com.reto.cuentas.exception.BusinessException;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuentaTest {

    @Test
    void retiroActualizaSaldoYRegistraMovimiento() {
        Cuenta cuenta = Cuenta.abrir("478758", TipoCuenta.AHORROS, new BigDecimal("2000"), true, "jlema");

        Movimiento m = Movimiento.registrar(cuenta, new BigDecimal("-575"), null);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425");
        assertThat(m.getSaldo()).isEqualByComparingTo("1425");
        assertThat(m.getTipoMovimiento()).isEqualTo(TipoMovimiento.RETIRO);
        assertThat(m.getFecha()).isNotNull();
    }

    @Test
    void retiroSinSaldoLanzaSaldoNoDisponibleYNoAlteraLaCuenta() {
        Cuenta cuenta = Cuenta.abrir("495878", TipoCuenta.AHORROS, BigDecimal.ZERO, true, "josorio");

        assertThatThrownBy(() -> cuenta.aplicarMovimiento(new BigDecimal("-1")))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("0");
    }

    @Test
    void retiroQueDejaSaldoEnCeroEsPermitido() {
        Cuenta cuenta = Cuenta.abrir("496825", TipoCuenta.AHORROS, new BigDecimal("540"), true, "mmontalvo");

        assertThat(cuenta.aplicarMovimiento(new BigDecimal("-540"))).isEqualByComparingTo("0");
    }

    @Test
    void cuentaInactivaNoAceptaMovimientos() {
        Cuenta cuenta = Cuenta.abrir("225487", TipoCuenta.CORRIENTE, new BigDecimal("100"), false, "mmontalvo");

        assertThatThrownBy(() -> cuenta.aplicarMovimiento(new BigDecimal("600")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactiva");
    }

    @Test
    void corregirUltimoMovimientoRecalculaSaldo() {
        Cuenta cuenta = Cuenta.abrir("225487", TipoCuenta.CORRIENTE, new BigDecimal("100"), true, "mmontalvo");
        Movimiento m = Movimiento.registrar(cuenta, new BigDecimal("600"), null);

        m.corregirValor(new BigDecimal("-50"));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("50");
        assertThat(m.getSaldo()).isEqualByComparingTo("50");
        assertThat(m.getTipoMovimiento()).isEqualTo(TipoMovimiento.RETIRO);
    }

    @Test
    void tipoCuentaAceptaVariantesDelEnunciado() {
        assertThat(TipoCuenta.from("Ahorro")).isEqualTo(TipoCuenta.AHORROS);
        assertThat(TipoCuenta.from("Ahorros")).isEqualTo(TipoCuenta.AHORROS);
        assertThat(TipoCuenta.from("corriente")).isEqualTo(TipoCuenta.CORRIENTE);
    }
}
