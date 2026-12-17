package com.reto.clientes.controller;

import com.reto.clientes.dto.ClientePatchRequest;
import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.service.ClienteService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(
        name = "Clientes",
        description = "Operaciones para la gestión de clientes"
)
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Consultar clientes")
    @ApiResponse(responseCode = "200",
            description = "Consulta exitosa")
    public ResponseEntity<List<ClienteResponse>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{clienteId}")
    @Operation(summary = "Consultar cliente por identificador")
    @ApiResponse(responseCode = "200",
            description = "Cliente encontrado")
    @ApiResponse(responseCode = "404",
            description = "Cliente no encontrado")
    public ResponseEntity<ClienteResponse> obtener(
            @PathVariable @Size(min = 1, max = 50)
            String clienteId) {

        return ResponseEntity.ok(
                clienteService.obtener(clienteId));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo cliente")
    @ApiResponse(responseCode = "201",
            description = "Cliente creado correctamente")
    @ApiResponse(responseCode = "400",
            description = "Datos de entrada no válidos")
    public ResponseEntity<ClienteResponse> crear(
            @Valid @RequestBody ClienteRequest request) {

        ClienteResponse creado = clienteService.crear(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{clienteId}")
                .buildAndExpand(creado.clienteId())
                .toUri();

        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{clienteId}")
    @Operation(summary = "Actualizar los datos del cliente")
    @ApiResponse(responseCode = "200",
            description = "Cliente actualizado")
    @ApiResponse(responseCode = "404",
            description = "Cliente no encontrado")
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable @Size(min = 1, max = 50)
            String clienteId,
            @Valid @RequestBody ClienteRequest request) {

        return ResponseEntity.ok(
                clienteService.actualizar(clienteId, request));
    }

    @PatchMapping("/{clienteId}")
    @Operation(summary = "Modificar parcialmente un cliente")
    @ApiResponse(responseCode = "200",
            description = "Cliente modificado")
    @ApiResponse(responseCode = "404",
            description = "Cliente no encontrado")
    public ResponseEntity<ClienteResponse> actualizarParcial(
            @PathVariable @Size(min = 1, max = 50)
            String clienteId,
            @Valid @RequestBody ClientePatchRequest request) {

        return ResponseEntity.ok(
                clienteService.actualizarParcial(clienteId, request));
    }

    @DeleteMapping("/{clienteId}")
    @Operation(summary = "Eliminar un cliente")
    @ApiResponse(responseCode = "204",
            description = "Cliente eliminado")
    @ApiResponse(responseCode = "404",
            description = "Cliente no encontrado")
    public ResponseEntity<Void> eliminar(
            @PathVariable @Size(min = 1, max = 50)
            String clienteId) {

        clienteService.eliminar(clienteId);

        return ResponseEntity.noContent().build();
    }
}