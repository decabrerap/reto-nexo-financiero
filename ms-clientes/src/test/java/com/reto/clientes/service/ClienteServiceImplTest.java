package com.reto.clientes.service;

import com.reto.clientes.domain.Cliente;
import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.exception.BusinessException;
import com.reto.clientes.mapper.ClienteMapper;
import com.reto.clientes.messaging.ClienteEvent;
import com.reto.clientes.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ClienteServiceImpl service;

    private final ClienteRequest request = new ClienteRequest("jlema", "Jose Lema", null, 30, "1712345678",
            "Otavalo sn y principal", "098254785", "1234", true);

    @BeforeEach
    void setUp() {
        service = new ClienteServiceImpl(clienteRepository, new ClienteMapper(), passwordEncoder, eventPublisher);
    }

    @Test
    void crearCifraContrasenaYPublicaEventoCreado() {
        given(clienteRepository.existsByClienteId("jlema")).willReturn(false);
        given(clienteRepository.existsByIdentificacion("1712345678")).willReturn(false);
        given(passwordEncoder.encode("1234")).willReturn("{bcrypt}hash");
        given(clienteRepository.save(any(Cliente.class))).willAnswer(inv -> inv.getArgument(0));

        ClienteResponse response = service.crear(request);

        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).save(clienteCaptor.capture());
        assertThat(clienteCaptor.getValue().getContrasena()).isEqualTo("{bcrypt}hash");
        assertThat(response.clienteId()).isEqualTo("jlema");

        ArgumentCaptor<ClienteEvent> eventCaptor = ArgumentCaptor.forClass(ClienteEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().tipo()).isEqualTo(ClienteEvent.TipoEvento.CREADO);
        assertThat(eventCaptor.getValue().routingKey()).isEqualTo("cliente.creado");
    }

    @Test
    void crearConIdentificacionDuplicadaLanzaBusinessException() {
        given(clienteRepository.existsByClienteId("jlema")).willReturn(false);
        given(clienteRepository.existsByIdentificacion("1712345678")).willReturn(true);

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("identificación");
        verify(clienteRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }
}
