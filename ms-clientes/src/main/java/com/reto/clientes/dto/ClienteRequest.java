package com.reto.clientes.dto;

import com.reto.clientes.domain.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload para crear (POST) o reemplazar (PUT) un cliente.
 * clienteId es opcional en la creación: si no se envía se genera uno.
 */
public record ClienteRequest(
        @Size(max = 50, message = "clienteId admite máximo 50 caracteres")
        String clienteId,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String nombre,

        Genero genero,

        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 130, message = "La edad no es válida")
        Integer edad,

        @NotBlank(message = "La identificación es obligatoria")
        @Size(max = 20, message = "La identificación admite máximo 20 caracteres")
        String identificacion,

        @Size(max = 200, message = "La dirección admite máximo 200 caracteres")
        String direccion,

        @Pattern(regexp = "^\\+?\\d{7,15}$", message = "El teléfono debe tener entre 7 y 15 dígitos")
        String telefono,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String contrasena,

        Boolean estado
) {
}
