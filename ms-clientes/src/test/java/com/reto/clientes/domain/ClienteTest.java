package com.reto.clientes.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** F5: prueba unitaria de la entidad de dominio Cliente. */
class ClienteTest {

    private Cliente nuevoCliente() {
        Cliente c = new Cliente();
        c.setClienteId("jlema");
        c.setNombre("Jose Lema");
        c.setGenero(Genero.MASCULINO);
        c.setEdad(30);
        c.setIdentificacion("1712345678");
        c.setDireccion("Otavalo sn y principal");
        c.setTelefono("098254785");
        c.cambiarContrasena("hash-1234");
        return c;
    }

    @Test
    @DisplayName("Cliente hereda los datos de Persona y nace activo")
    void clienteHeredaDePersonaYNaceActivo() {
        Cliente cliente = nuevoCliente();

        assertThat(cliente).isInstanceOf(Persona.class);
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getIdentificacion()).isEqualTo("1712345678");
        assertThat(cliente.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("Cliente puede desactivarse y reactivarse")
    void clientePuedeDesactivarseYActivarse() {
        Cliente cliente = nuevoCliente();

        cliente.desactivar();
        assertThat(cliente.estaActivo()).isFalse();
        assertThat(cliente.getEstado()).isFalse();

        cliente.activar();
        assertThat(cliente.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("No se permite asignar una contraseña vacía")
    void noPermiteContrasenaVacia() {
        Cliente cliente = nuevoCliente();

        assertThatThrownBy(() -> cliente.cambiarContrasena(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La contraseña no puede estar vacía");
        assertThat(cliente.getContrasena()).isEqualTo("hash-1234");
    }
}
