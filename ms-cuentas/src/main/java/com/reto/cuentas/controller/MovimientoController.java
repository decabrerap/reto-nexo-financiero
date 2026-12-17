package com.reto.cuentas.controller;

import com.reto.cuentas.dto.MovimientoDtos.MovimientoRequest;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoResponse;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoUpdateRequest;
import com.reto.cuentas.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Tag(
        name = "Movimientos",
        description = "Gestión de operaciones financieras y movimientos bancarios"
)
public class MovimientoController {

    private final MovimientoService movimientoService;

    @GetMapping
    @Operation(summary = "Consultar movimientos con filtro opcional por cuenta")
    @ApiResponse(responseCode = "200",
            description = "Consulta exitosa")
    @ApiResponse(responseCode = "400",
            description = "Parámetro de consulta no válido")
    public ResponseEntity<List<MovimientoResponse>> listar(
            @RequestParam(required = false)
            @Size(max = 20) String numeroCuenta) {

        return ResponseEntity.ok(
                movimientoService.listar(numeroCuenta));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar movimiento por identificador")
    @ApiResponse(responseCode = "200",
            description = "Movimiento encontrado")
    @ApiResponse(responseCode = "404",
            description = "Movimiento no encontrado")
    public ResponseEntity<MovimientoResponse> obtener(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                movimientoService.obtener(id));
    }

    @PostMapping
    @Operation(
            summary = "Registrar una operación financiera",
            description = "Los valores positivos representan depósitos "
                    + "y los negativos representan retiros"
    )
    @ApiResponse(responseCode = "201",
            description = "Movimiento registrado correctamente")
    @ApiResponse(responseCode = "400",
            description = "Datos de entrada no válidos")
    public ResponseEntity<MovimientoResponse> registrar(
            @Valid @RequestBody MovimientoRequest request) {

        MovimientoResponse creado = movimientoService.registrar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();

        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corregir el último movimiento de una cuenta")
    @ApiResponse(responseCode = "200",
            description = "Movimiento actualizado")
    @ApiResponse(responseCode = "404",
            description = "Movimiento no encontrado")
    public ResponseEntity<MovimientoResponse> actualizar(
            @PathVariable @Positive Long id,
            @Valid @RequestBody MovimientoUpdateRequest request) {

        return ResponseEntity.ok(
                movimientoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Revertir y eliminar el último movimiento de una cuenta")
    @ApiResponse(responseCode = "204",
            description = "Movimiento eliminado correctamente")
    @ApiResponse(responseCode = "404",
            description = "Movimiento no encontrado")
    public ResponseEntity<Void> eliminar(
            @PathVariable @Positive Long id) {

        movimientoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}