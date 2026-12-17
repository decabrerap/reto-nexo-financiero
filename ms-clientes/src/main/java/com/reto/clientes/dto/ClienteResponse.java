package com.reto.clientes.dto;

import com.reto.clientes.domain.Genero;

/** Respuesta pública del cliente. Nunca expone la contraseña. */
public record ClienteResponse(
        Long id,
        String clienteId,
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {
}
