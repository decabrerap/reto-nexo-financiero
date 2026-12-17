package com.reto.cuentas.service;

import com.reto.cuentas.dto.CuentaDtos.CuentaPatchRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaResponse;
import com.reto.cuentas.dto.CuentaDtos.CuentaUpdateRequest;

import java.util.List;

public interface CuentaService {

    List<CuentaResponse> listar(String clienteId);

    CuentaResponse obtener(String numeroCuenta);

    CuentaResponse crear(CuentaRequest request);

    CuentaResponse actualizar(String numeroCuenta, CuentaUpdateRequest request);

    CuentaResponse actualizarParcial(String numeroCuenta, CuentaPatchRequest request);

    void eliminar(String numeroCuenta);
}
