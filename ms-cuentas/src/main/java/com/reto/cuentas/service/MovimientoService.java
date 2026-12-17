package com.reto.cuentas.service;

import com.reto.cuentas.dto.MovimientoDtos.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoResponse;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoUpdateRequest;

import java.util.List;

public interface MovimientoService {

    List<MovimientoResponse> listar(String numeroCuenta);

    MovimientoResponse obtener(Long id);

    MovimientoResponse registrar(MovimientoRequest request);

    MovimientoResponse actualizar(Long id, MovimientoUpdateRequest request);

    void eliminar(Long id);
}
