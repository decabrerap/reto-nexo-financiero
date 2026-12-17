package com.reto.clientes.controller;

import com.reto.clientes.domain.Genero;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.exception.BusinessException;
import com.reto.clientes.exception.ResourceNotFoundException;
import com.reto.clientes.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /api/clientes (capa web aislada). */
@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    private final ClienteResponse joseLema = new ClienteResponse(1L, "jlema", "Jose Lema", Genero.MASCULINO, 30,
            "1712345678", "Otavalo sn y principal", "098254785", true);

    @Test
    void crearClienteRetorna201ConLocationYSinContrasena() throws Exception {
        given(clienteService.crear(any())).willReturn(joseLema);

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":"jlema","nombre":"Jose Lema","genero":"M","edad":30,
                                 "identificacion":"1712345678","direccion":"Otavalo sn y principal",
                                 "telefono":"098254785","contrasena":"1234","estado":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/clientes/jlema"))
                .andExpect(jsonPath("$.clienteId").value("jlema"))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }

    @Test
    void crearClienteInvalidoRetorna400ConDetalle() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"","identificacion":"","contrasena":"1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Datos de entrada no válidos"))
                .andExpect(jsonPath("$.details", hasItem("nombre: El nombre es obligatorio")));

        verifyNoInteractions(clienteService);
    }

    @Test
    void obtenerClienteInexistenteRetorna404() throws Exception {
        given(clienteService.obtener("noexiste"))
                .willThrow(new ResourceNotFoundException("Cliente no encontrado: noexiste"));

        mockMvc.perform(get("/api/clientes/noexiste"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Cliente no encontrado: noexiste"));
    }

    @Test
    void crearClienteDuplicadoRetorna409() throws Exception {
        given(clienteService.crear(any())).willThrow(new BusinessException("Ya existe un cliente con clienteId jlema"));

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":"jlema","nombre":"Jose Lema","identificacion":"1712345678","contrasena":"1234"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe un cliente con clienteId jlema"));
    }
}
