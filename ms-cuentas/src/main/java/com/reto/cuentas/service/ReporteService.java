package com.reto.cuentas.service;

import com.reto.cuentas.dto.ReporteDtos.EstadoCuentaResponse;

public interface ReporteService {

    EstadoCuentaResponse estadoDeCuenta(String clienteId, String rangoFechas);
}
