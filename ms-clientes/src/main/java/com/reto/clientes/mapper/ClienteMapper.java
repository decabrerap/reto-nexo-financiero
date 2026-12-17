package com.reto.clientes.mapper;

import com.reto.clientes.domain.Cliente;
import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(
                c.getId(), c.getClienteId(), c.getNombre(), c.getGenero(), c.getEdad(),
                c.getIdentificacion(), c.getDireccion(), c.getTelefono(), c.getEstado());
    }

    /** Copia los datos personales del request (no toca clienteId ni contraseña). */
    public void copyPersonalData(ClienteRequest r, Cliente c) {
        c.setNombre(r.nombre().trim());
        c.setGenero(r.genero());
        c.setEdad(r.edad());
        c.setIdentificacion(r.identificacion().trim());
        c.setDireccion(r.direccion());
        c.setTelefono(r.telefono());
        c.setEstado(r.estado() == null ? Boolean.TRUE : r.estado());
    }
}
