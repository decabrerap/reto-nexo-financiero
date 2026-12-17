package com.reto.cuentas.service;

import com.reto.cuentas.domain.Cuenta;
import com.reto.cuentas.domain.Movimiento;
import com.reto.cuentas.domain.TipoMovimiento;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoResponse;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoUpdateRequest;
import com.reto.cuentas.exception.BusinessException;
import com.reto.cuentas.exception.ResourceNotFoundException;
import com.reto.cuentas.mapper.CuentasMapper;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final CuentasMapper mapper;

    @Override
    public List<MovimientoResponse> listar(String numeroCuenta) {

        List<Movimiento> movimientos =
                (numeroCuenta == null || numeroCuenta.isBlank())
                        ? movimientoRepository.findAllConCuenta()
                        : movimientoRepository
                        .findByCuentaNumeroCuentaOrderByIdAsc(numeroCuenta);

        return movimientos.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public MovimientoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    /**
     * Registra el movimiento y actualiza el saldo disponible
     * dentro de una misma transacción.
     * El bloqueo pesimista evita modificaciones concurrentes
     * del saldo de la cuenta.
     */
    @Override
    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request) {

        BigDecimal valor = normalizarValor(
                request.tipoMovimiento(),
                request.valor());

        Cuenta cuenta = buscarCuentaBloqueada(
                request.numeroCuenta());

        Movimiento movimiento = Movimiento.registrar(
                cuenta,
                valor,
                request.fecha());

        return mapper.toResponse(
                movimientoRepository.save(movimiento));
    }

    /**
     * Solo permite corregir el último movimiento registrado,
     * preservando la consistencia de los saldos posteriores.
     */
    @Override
    @Transactional
    public MovimientoResponse actualizar(
            Long id,
            MovimientoUpdateRequest request) {

        Movimiento movimiento = buscarUltimoBloqueando(id);

        movimiento.corregirValor(
                normalizarValor(
                        request.tipoMovimiento(),
                        request.valor()));

        return mapper.toResponse(
                movimientoRepository.save(movimiento));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {

        Movimiento movimiento = buscarUltimoBloqueando(id);

        movimiento.getCuenta()
                .revertirMovimiento(movimiento.getValor());

        movimientoRepository.delete(movimiento);
    }

    private Movimiento buscar(Long id) {
        return movimientoRepository.findWithCuentaById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado"));
    }

    private Cuenta buscarCuentaBloqueada(String numeroCuenta) {
        return cuentaRepository
                .findByNumeroCuentaForUpdate(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada"));
    }

    private Movimiento buscarUltimoBloqueando(Long id) {

        // Bloquea la cuenta antes de cargar el movimiento.
        String numeroCuenta = movimientoRepository
                .findNumeroCuentaByMovimientoId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado"));

        buscarCuentaBloqueada(numeroCuenta);

        // Consulta el movimiento con la cuenta bloqueada.
        Movimiento movimiento = buscar(id);

        Long ultimoId = movimientoRepository
                .findTopByCuentaIdOrderByIdDesc(
                        movimiento.getCuenta().getId())
                .map(Movimiento::getId)
                .orElse(null);

        if (!id.equals(ultimoId)) {
            throw new BusinessException(
                    "Solo se puede modificar o eliminar "
                            + "el último movimiento de la cuenta");
        }

        return movimiento;
    }

    /**
     * Normaliza el signo del valor según el tipo de movimiento.
     * Si no se especifica el tipo, conserva el signo recibido.
     */
    static BigDecimal normalizarValor(
            TipoMovimiento tipo,
            BigDecimal valor) {

        if (valor == null || valor.signum() == 0) {
            throw new BusinessException(
                    "El valor del movimiento debe ser distinto de cero");
        }

        if (tipo == null) {
            return valor;
        }

        return tipo == TipoMovimiento.RETIRO
                ? valor.abs().negate()
                : valor.abs();
    }
}