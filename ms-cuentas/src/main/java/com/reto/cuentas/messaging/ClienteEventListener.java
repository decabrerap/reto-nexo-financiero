package com.reto.cuentas.messaging;

import com.reto.cuentas.service.ClienteReplicaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor asíncrono de eventos de ms-clientes. Si falla, Spring reintenta
 * (ver spring.rabbitmq.listener.simple.retry) y luego envía el mensaje a la DLQ.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventListener {

    private final ClienteReplicaService clienteReplicaService;

    @RabbitListener(queues = "${app.messaging.queue}")
    public void onClienteEvent(ClienteEvent event) {
        log.info("Evento recibido {} clienteId={}", event.tipo(), event.clienteId());
        clienteReplicaService.aplicar(event);
    }
}
