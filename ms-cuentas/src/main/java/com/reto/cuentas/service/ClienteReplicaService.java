package com.reto.cuentas.service;

import com.reto.cuentas.domain.ClienteReplica;
import com.reto.cuentas.messaging.ClienteEvent;
import com.reto.cuentas.repository.ClienteReplicaRepository;
import com.reto.cuentas.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Aplica los eventos de clientes sobre la réplica local. Idempotente y tolerante a desorden. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteReplicaService {

    private final ClienteReplicaRepository clienteReplicaRepository;
    private final CuentaRepository cuentaRepository;

    @Transactional
    public void aplicar(ClienteEvent event) {
        if (event == null || event.clienteId() == null || event.tipo() == null) {
            throw new IllegalArgumentException("Evento de cliente inválido: " + event);
        }
        LocalDateTime ocurridoEn = event.ocurridoEn() == null
                ? LocalDateTime.now()
                : event.ocurridoEn().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();

        ClienteReplica replica = clienteReplicaRepository.findById(event.clienteId()).orElseGet(() -> {
            ClienteReplica r = new ClienteReplica();
            r.setClienteId(event.clienteId());
            return r;
        });

        if (replica.getActualizadoEn() != null && replica.getActualizadoEn().isAfter(ocurridoEn)) {
            log.info("Evento {} de {} ignorado por ser anterior al estado actual", event.tipo(), event.clienteId());
            return;
        }

        replica.setNombre(event.nombre());
        replica.setIdentificacion(event.identificacion());
        replica.setActualizadoEn(ocurridoEn);

        if (event.tipo() == ClienteEvent.TipoEvento.ELIMINADO) {
            replica.setEstado(Boolean.FALSE);
            int cuentas = cuentaRepository.desactivarPorCliente(event.clienteId());
            log.info("Cliente {} eliminado: {} cuenta(s) inactivada(s)", event.clienteId(), cuentas);
        } else {
            replica.setEstado(event.estado() == null ? Boolean.TRUE : event.estado());
        }
        clienteReplicaRepository.save(replica);
    }
}
