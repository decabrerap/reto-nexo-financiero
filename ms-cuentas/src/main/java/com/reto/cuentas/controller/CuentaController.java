package com.reto.cuentas.controller;

import com.reto.cuentas.dto.CuentaDtos.CuentaPatchRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaRequest;
import com.reto.cuentas.dto.CuentaDtos.CuentaResponse;
import com.reto.cuentas.dto.CuentaDtos.CuentaUpdateRequest;
import com.reto.cuentas.service.CuentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Operaciones para la gestión de cuentas bancarias")
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    @Operation(summary = "Consultar cuentas con filtro opcional por cliente")
    @ApiResponse(responseCode = "200", description = "Consulta exitosa")
    @ApiResponse(responseCode = "400", description = "Parámetro de consulta no válido")
    public ResponseEntity<List<CuentaResponse>> listar(@RequestParam(required = false) @Size(max = 50) String clienteId) {

        return ResponseEntity.ok(cuentaService.listar(clienteId));
    }

    @GetMapping("/{numeroCuenta}")
    @Operation(summary = "Consultar cuenta por número")
    @ApiResponse(responseCode = "200", description = "Cuenta encontrada")
    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    public ResponseEntity<CuentaResponse> obtener(@PathVariable @Size(min = 1, max = 20) String numeroCuenta) {

        return ResponseEntity.ok(cuentaService.obtener(numeroCuenta));
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva cuenta bancaria")
    @ApiResponse(responseCode = "201", description = "Cuenta creada correctamente")
    @ApiResponse(responseCode = "400", description = "Datos de entrada no válidos")
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {

        CuentaResponse creada = cuentaService.crear(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{numeroCuenta}").buildAndExpand(creada.numeroCuenta()).toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{numeroCuenta}")
    @Operation(summary = "Actualizar el tipo y estado de la cuenta")
    @ApiResponse(responseCode = "200", description = "Cuenta actualizada")
    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    public ResponseEntity<CuentaResponse> actualizar(@PathVariable @Size(min = 1, max = 20) String numeroCuenta, @Valid @RequestBody CuentaUpdateRequest request) {

        return ResponseEntity.ok(cuentaService.actualizar(numeroCuenta, request));
    }

    @PatchMapping("/{numeroCuenta}")
    @Operation(summary = "Modificar parcialmente una cuenta")
    @ApiResponse(responseCode = "200", description = "Cuenta modificada")
    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    public ResponseEntity<CuentaResponse> actualizarParcial(@PathVariable @Size(min = 1, max = 20) String numeroCuenta, @Valid @RequestBody CuentaPatchRequest request) {

        return ResponseEntity.ok(cuentaService.actualizarParcial(numeroCuenta, request));
    }

    @DeleteMapping("/{numeroCuenta}")
    @Operation(summary = "Eliminar una cuenta sin movimientos asociados")
    @ApiResponse(responseCode = "204", description = "Cuenta eliminada")
    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    public ResponseEntity<Void> eliminar(@PathVariable @Size(min = 1, max = 20) String numeroCuenta) {

        cuentaService.eliminar(numeroCuenta);

        return ResponseEntity.noContent().build();
    }
}