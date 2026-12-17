package com.reto.clientes.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cliente hereda de Persona. clienteId es la clave única de negocio que comparten
 * los microservicios; la PK técnica se hereda de Persona.
 */
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "persona_id")
@Getter
@Setter
@NoArgsConstructor
public class Cliente extends Persona {

    @Column(name = "cliente_id", nullable = false, unique = true, length = 50)
    private String clienteId;

    @Column(name = "contrasena", nullable = false, length = 100)
    private String contrasena;

    @Column(name = "estado", nullable = false)
    private Boolean estado = Boolean.TRUE;

    public boolean estaActivo() {
        return Boolean.TRUE.equals(estado);
    }

    public void activar() {
        this.estado = Boolean.TRUE;
    }

    public void desactivar() {
        this.estado = Boolean.FALSE;
    }

    /** Recibe la contraseña ya cifrada: el dominio nunca guarda texto plano. */
    public void cambiarContrasena(String contrasenaCifrada) {
        if (contrasenaCifrada == null || contrasenaCifrada.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        this.contrasena = contrasenaCifrada;
    }
}
