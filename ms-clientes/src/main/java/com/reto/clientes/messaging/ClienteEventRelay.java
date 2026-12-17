package com.reto.clientes.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Publica a RabbitMQ los eventos de dominio SOLO después de que la transacción
 * se confirma, evitando notificar cambios que luego se revierten.
 * (Mejora para producción: patrón Transactional Outbox para garantía at-least-once.)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventRelay {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.messaging.exchange}")
    private String exchange;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onClienteEvent(ClienteEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchange, event.routingKey(), event);
            log.info("Evento publicado {} clienteId={}", event.tipo(), event.clienteId());
        } catch (AmqpException ex) {
            log.error("No se pudo publicar el evento {} del cliente {}", event.tipo(), event.clienteId(), ex);
        }
    }
}
