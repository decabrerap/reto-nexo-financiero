package com.reto.cuentas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Proyección local (read model) de los clientes, alimentada de forma asíncrona por los
 * eventos de ms-clientes. Permite validar cuentas y armar reportes sin llamadas
 * síncronas entre microservicios (menor acoplamiento y mayor resiliencia).
 */
@Entity
@Table(name = "cliente_replica")
@Getter
@Setter
@NoArgsConstructor
public class ClienteReplica {

    @Id
    @Column(name = "cliente_id", length = 50)
    private String clienteId;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "identificacion", length = 20)
    private String identificacion;

    @Column(name = "estado", nullable = false)
    private Boolean estado;

    /** Momento del último evento aplicado: descarta eventos viejos o fuera de orden. */
    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    public boolean estaActivo() {
        return Boolean.TRUE.equals(estado);
    }
}
