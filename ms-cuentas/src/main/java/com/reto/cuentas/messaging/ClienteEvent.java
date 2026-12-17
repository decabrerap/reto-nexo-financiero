package com.reto.cuentas.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.OffsetDateTime;

/** Contrato del evento publicado por ms-clientes (tolerante a campos nuevos). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteEvent(
        String eventId,
        TipoEvento tipo,
        String clienteId,
        String nombre,
        String identificacion,
        Boolean estado,
        OffsetDateTime ocurridoEn
) {
    public enum TipoEvento { CREADO, ACTUALIZADO, ELIMINADO }
}
