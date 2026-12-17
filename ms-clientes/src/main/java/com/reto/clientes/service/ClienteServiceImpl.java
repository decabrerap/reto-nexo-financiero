package com.reto.clientes.service;

import com.reto.clientes.domain.Cliente;
import com.reto.clientes.dto.ClientePatchRequest;
import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.exception.BusinessException;
import com.reto.clientes.exception.ResourceNotFoundException;
import com.reto.clientes.mapper.ClienteMapper;
import com.reto.clientes.messaging.ClienteEvent;
import com.reto.clientes.messaging.ClienteEvent.TipoEvento;
import com.reto.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Override
    public ClienteResponse obtener(String clienteId) {
        return clienteMapper.toResponse(buscar(clienteId));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest request) {

        String clienteId = generarClienteId(request.clienteId());

        validarNuevoCliente(
                clienteId,
                request.identificacion().trim());

        Cliente cliente = new Cliente();
        cliente.setClienteId(clienteId);

        clienteMapper.copyPersonalData(request, cliente);

        cliente.cambiarContrasena(
                passwordEncoder.encode(request.contrasena()));

        return guardarYPublicar(cliente, TipoEvento.CREADO);
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(
            String clienteId,
            ClienteRequest request) {

        Cliente cliente = buscar(clienteId);

        validarIdentificacionDisponible(
                cliente,
                request.identificacion().trim());

        clienteMapper.copyPersonalData(request, cliente);

        cliente.cambiarContrasena(
                passwordEncoder.encode(request.contrasena()));

        return guardarYPublicar(cliente, TipoEvento.ACTUALIZADO);
    }

    @Override
    @Transactional
    public ClienteResponse actualizarParcial(
            String clienteId,
            ClientePatchRequest request) {

        Cliente cliente = buscar(clienteId);

        if (request.nombre() != null) {
            cliente.setNombre(request.nombre().trim());
        }

        if (request.genero() != null) {
            cliente.setGenero(request.genero());
        }

        if (request.edad() != null) {
            cliente.setEdad(request.edad());
        }

        if (request.direccion() != null) {
            cliente.setDireccion(request.direccion());
        }

        if (request.telefono() != null) {
            cliente.setTelefono(request.telefono());
        }

        if (request.contrasena() != null) {
            cliente.cambiarContrasena(
                    passwordEncoder.encode(request.contrasena()));
        }

        if (request.estado() != null) {
            if (request.estado()) {
                cliente.activar();
            } else {
                cliente.desactivar();
            }
        }

        return guardarYPublicar(cliente, TipoEvento.ACTUALIZADO);
    }

    @Override
    @Transactional
    public void eliminar(String clienteId) {

        Cliente cliente = buscar(clienteId);

        clienteRepository.delete(cliente);

        eventPublisher.publishEvent(
                ClienteEvent.of(TipoEvento.ELIMINADO, cliente));
    }

    private Cliente buscar(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado: " + clienteId));
    }

    private String generarClienteId(String clienteId) {
        return clienteId == null || clienteId.isBlank()
                ? UUID.randomUUID().toString()
                : clienteId.trim();
    }

    private void validarNuevoCliente(
            String clienteId,
            String identificacion) {

        if (clienteRepository.existsByClienteId(clienteId)) {
            throw new BusinessException(
                    "Ya existe un cliente con el identificador proporcionado");
        }

        if (clienteRepository.existsByIdentificacion(identificacion)) {
            throw new BusinessException(
                    "La identificación proporcionada ya está registrada");
        }
    }

    private void validarIdentificacionDisponible(
            Cliente cliente,
            String identificacion) {

        if (!identificacion.equals(cliente.getIdentificacion())
                && clienteRepository.existsByIdentificacion(identificacion)) {

            throw new BusinessException(
                    "La identificación proporcionada ya está registrada");
        }
    }

    private ClienteResponse guardarYPublicar(
            Cliente cliente,
            TipoEvento tipoEvento) {

        Cliente guardado = clienteRepository.save(cliente);

        eventPublisher.publishEvent(
                ClienteEvent.of(tipoEvento, guardado));

        return clienteMapper.toResponse(guardado);
    }
}