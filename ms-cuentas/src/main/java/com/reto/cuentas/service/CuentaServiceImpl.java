package com.reto.cuentas.service;

import com.reto.cuentas.domain.ClienteReplica;
import com.reto.cuentas.domain.Cuenta;
import com.reto.cuentas.dto.CuentaDtos.CuentaPatchRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaResponse;
import com.reto.cuentas.dto.CuentaDtos.CuentaUpdateRequest;
import com.reto.cuentas.exception.BusinessException;
import com.reto.cuentas.exception.ResourceNotFoundException;
import com.reto.cuentas.mapper.CuentasMapper;
import com.reto.cuentas.repository.ClienteReplicaRepository;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final ClienteReplicaRepository clienteReplicaRepository;
    private final CuentasMapper mapper;

    @Override
    public List<CuentaResponse> listar(String clienteId) {
        List<Cuenta> cuentas = (clienteId == null || clienteId.isBlank())
                ? cuentaRepository.findAll()
                : cuentaRepository.findByClienteIdOrderByNumeroCuenta(clienteId);

        return cuentas.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public CuentaResponse obtener(String numeroCuenta) {
        return mapper.toResponse(buscar(numeroCuenta));
    }

    @Override
    @Transactional
    public CuentaResponse crear(CuentaRequest request) {

        ClienteReplica cliente = clienteReplicaRepository
                .findById(request.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado o aún no sincronizado"));

        if (!cliente.estaActivo()) {
            throw new BusinessException(
                    "El cliente asociado a la cuenta está inactivo");
        }

        if (cuentaRepository.existsByNumeroCuenta(request.numeroCuenta())) {
            throw new BusinessException(
                    "El número de cuenta proporcionado ya está registrado");
        }

        Cuenta cuenta = Cuenta.abrir(
                request.numeroCuenta(),
                request.tipoCuenta(),
                request.saldoInicial(),
                request.estado(),
                request.clienteId());

        return mapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaResponse actualizar(
            String numeroCuenta,
            CuentaUpdateRequest request) {

        Cuenta cuenta = buscar(numeroCuenta);

        cuenta.setTipoCuenta(request.tipoCuenta());
        cuenta.setEstado(request.estado());

        return mapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaResponse actualizarParcial(
            String numeroCuenta,
            CuentaPatchRequest request) {

        Cuenta cuenta = buscar(numeroCuenta);

        if (request.tipoCuenta() != null) {
            cuenta.setTipoCuenta(request.tipoCuenta());
        }

        if (request.estado() != null) {
            cuenta.setEstado(request.estado());
        }

        return mapper.toResponse(cuentaRepository.save(cuenta));
    }

    /**
     * Preserva la trazabilidad de las operaciones financieras.
     * Una cuenta con movimientos debe inactivarse.
     */
    @Override
    @Transactional
    public void eliminar(String numeroCuenta) {

        Cuenta cuenta = buscar(numeroCuenta);

        if (movimientoRepository.existsByCuentaId(cuenta.getId())) {
            throw new BusinessException(
                    "La cuenta tiene movimientos registrados; "
                            + "inactívela en lugar de eliminarla");
        }

        cuentaRepository.delete(cuenta);
    }

    private Cuenta buscar(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada"));
    }
}