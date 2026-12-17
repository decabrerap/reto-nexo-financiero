package com.reto.clientes.dto;

import com.reto.clientes.domain.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Actualización parcial (PATCH): solo se modifican los campos no nulos. */
public record ClientePatchRequest(
        @Size(min = 1, max = 100, message = "El nombre admite entre 1 y 100 caracteres")
        String nombre,

        Genero genero,

        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 130, message = "La edad no es válida")
        Integer edad,

        @Size(max = 200, message = "La dirección admite máximo 200 caracteres")
        String direccion,

        @Pattern(regexp = "^\\+?\\d{7,15}$", message = "El teléfono debe tener entre 7 y 15 dígitos")
        String telefono,

        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String contrasena,

        Boolean estado
) {
}
