package com.reto.cuentas.controller;

import com.reto.cuentas.dto.ReporteDtos.EstadoCuentaResponse;
import com.reto.cuentas.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(
        name = "Reportes",
        description = "Consulta de estados de cuenta y movimientos financieros"
)
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    @Operation(
            summary = "Consultar estado de cuenta",
            description = "Genera el estado de cuenta de un cliente "
                    + "dentro de un rango de fechas"
    )
    @ApiResponse(responseCode = "200",
            description = "Reporte generado correctamente")
    @ApiResponse(responseCode = "400",
            description = "Parámetros de consulta no válidos")
    @ApiResponse(responseCode = "404",
            description = "Cliente no encontrado")
    public ResponseEntity<EstadoCuentaResponse> estadoDeCuenta(

            @Parameter(
                    description = "Identificador del cliente",
                    example = "mmontalvo"
            )
            @RequestParam
            @NotBlank
            @Size(max = 50)
            String clienteId,

            @Parameter(
                    description = "Rango de fechas inicio,fin "
                            + "(yyyy-MM-dd o dd/MM/yyyy)",
                    example = "2022-02-01,2022-02-10"
            )
            @RequestParam
            @NotBlank
            String fecha) {

        return ResponseEntity.ok(
                reporteService.estadoDeCuenta(clienteId, fecha));
    }
}