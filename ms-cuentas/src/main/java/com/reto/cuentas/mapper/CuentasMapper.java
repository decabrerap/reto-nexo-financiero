package com.reto.cuentas.mapper;

import com.reto.cuentas.domain.Cuenta;
import com.reto.cuentas.domain.Movimiento;
import com.reto.cuentas.domain.TipoMovimiento;
import com.reto.cuentas.dto.CuentaDtos.CuentaResponse;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoResponse;
import org.springframework.stereotype.Component;

@Component
public class CuentasMapper {

    public CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(c.getId(), c.getNumeroCuenta(), c.getTipoCuenta(), c.getSaldoInicial(),
                c.getSaldoDisponible(), c.getEstado(), c.getClienteId());
    }

    public MovimientoResponse toResponse(Movimiento m) {
        String descripcion = (m.getTipoMovimiento() == TipoMovimiento.RETIRO ? "Retiro de " : "Deposito de ")
                + m.getValor().abs().stripTrailingZeros().toPlainString();
        return new MovimientoResponse(m.getId(), m.getFecha(), m.getCuenta().getNumeroCuenta(),
                m.getTipoMovimiento(), m.getValor(), m.getSaldo(), descripcion);
    }
}
