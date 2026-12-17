package com.reto.cuentas.service;

import com.reto.cuentas.domain.ClienteReplica;
import com.reto.cuentas.domain.Cuenta;
import com.reto.cuentas.domain.Movimiento;
import com.reto.cuentas.dto.ReporteDtos.CuentaReporte;
import com.reto.cuentas.dto.ReporteDtos.EstadoCuentaResponse;
import com.reto.cuentas.dto.ReporteDtos.MovimientoReporte;
import com.reto.cuentas.exception.ResourceNotFoundException;
import com.reto.cuentas.repository.ClienteReplicaRepository;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final ClienteReplicaRepository clienteReplicaRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    @Value("${app.reportes.max-dias:366}")
    private int maxDias;

    @Override
    public EstadoCuentaResponse estadoDeCuenta(String clienteId, String rangoFechas) {

        RangoFechas rango = RangoFechas.parse(rangoFechas, maxDias);

        ClienteReplica cliente = clienteReplicaRepository.findById(clienteId).orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        List<Cuenta> cuentas = cuentaRepository.findByClienteIdOrderByNumeroCuenta(clienteId);

        // Consulta consolidada de movimientos del rango.
        List<Movimiento> movimientos = movimientoRepository.findReporte(clienteId, rango.desde(), rango.hastaExclusivo());

        // Agrupación en memoria para evitar consultas por cada cuenta.
        Map<Long, List<Movimiento>> porCuenta = movimientos.stream().collect(Collectors.groupingBy(m -> m.getCuenta().getId()));

        List<CuentaReporte> cuentasReporte = cuentas.stream().map(cuenta -> {

            List<Movimiento> movimientosCuenta = porCuenta.getOrDefault(cuenta.getId(), List.of());

            return new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getTipoCuenta(), cuenta.getSaldoInicial(), cuenta.getSaldoDisponible(), cuenta.getEstado(), sumar(movimientosCuenta, v -> v.signum() > 0), sumar(movimientosCuenta, v -> v.signum() < 0).abs());
        }).toList();

        List<MovimientoReporte> detalle = movimientos.stream().map(movimiento -> new MovimientoReporte(movimiento.getFecha().toLocalDate(), cliente.getNombre(), movimiento.getCuenta().getNumeroCuenta(), movimiento.getCuenta().getTipoCuenta(), movimiento.getCuenta().getSaldoInicial(), movimiento.getCuenta().getEstado(), movimiento.getValor(), movimiento.getSaldo())).toList();

        return new EstadoCuentaResponse(clienteId, cliente.getNombre(), rango.inicio(), rango.fin(), sumar(movimientos, v -> v.signum() > 0), sumar(movimientos, v -> v.signum() < 0).abs(), cuentasReporte, detalle);
    }

    private BigDecimal sumar(List<Movimiento> movimientos, Predicate<BigDecimal> filtro) {

        return movimientos.stream().map(Movimiento::getValor).filter(filtro).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}