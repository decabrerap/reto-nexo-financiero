package com.reto.clientes.messaging;

import com.reto.clientes.domain.Cliente;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Evento de integración publicado a RabbitMQ cuando cambia un cliente.
 * Es el contrato asíncrono con ms-cuentas (no expone datos sensibles).
 */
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

    public static ClienteEvent of(TipoEvento tipo, Cliente c) {
        return new ClienteEvent(UUID.randomUUID().toString(), tipo, c.getClienteId(), c.getNombre(),
                c.getIdentificacion(), c.getEstado(), OffsetDateTime.now());
    }

    public String routingKey() {
        return "cliente." + tipo.name().toLowerCase();
    }
}
