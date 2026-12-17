package com.reto.cuentas.integration;

import com.reto.cuentas.messaging.ClienteEvent;
import com.reto.cuentas.repository.CuentaRepository;
import com.reto.cuentas.service.ClienteReplicaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * F6: prueba de integración. Levanta el contexto completo (web + servicios + JPA sobre H2)
 * y recorre el caso de uso de Marianela Montalvo del enunciado:
 * evento de cliente -> cuentas -> movimientos -> "Saldo no disponible" -> reporte.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CuentasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ClienteReplicaService clienteReplicaService;
    @Autowired
    private CuentaRepository cuentaRepository;

    @Test
    void flujoCompletoDeCuentasMovimientosYReporte() throws Exception {
        // 1) Llega (de forma asíncrona) el evento de creación del cliente desde ms-clientes
        clienteReplicaService.aplicar(new ClienteEvent(UUID.randomUUID().toString(), ClienteEvent.TipoEvento.CREADO,
                "mmontalvo", "Marianela Montalvo", "1700000002", true, OffsetDateTime.now()));

        // 2) Creación de cuentas
        crearCuenta("225487", "Corriente", 100);
        crearCuenta("496825", "Ahorros", 540);

        // 3) Movimientos: depósito de 600 y retiro de 540
        mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"225487","valor":600,"fecha":"2022-02-10T10:00:00"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(700))
                .andExpect(jsonPath("$.tipoMovimiento").value("DEPOSITO"));

        mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"496825","tipoMovimiento":"RETIRO","valor":540,"fecha":"2022-02-08T09:00:00"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(-540))
                .andExpect(jsonPath("$.saldo").value(0));

        // 4) F3: retiro sin saldo
        mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"496825","valor":-1}"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));

        assertThat(cuentaRepository.findByNumeroCuenta("496825").orElseThrow().getSaldoDisponible())
                .isEqualByComparingTo("0");

        // 5) F4: reporte de estado de cuenta
        mockMvc.perform(get("/api/reportes")
                        .param("clienteId", "mmontalvo")
                        .param("fecha", "2022-02-01,2022-02-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.cuentas", hasSize(2)))
                .andExpect(jsonPath("$.movimientos", hasSize(2)))
                .andExpect(jsonPath("$.movimientos[0].fecha").value("10/02/2022"))
                .andExpect(jsonPath("$.movimientos[0].numeroCuenta").value("225487"))
                .andExpect(jsonPath("$.movimientos[0].saldoInicial").value(100))
                .andExpect(jsonPath("$.movimientos[0].movimiento").value(600))
                .andExpect(jsonPath("$.movimientos[0].saldoDisponible").value(700))
                .andExpect(jsonPath("$.movimientos[1].movimiento").value(-540))
                .andExpect(jsonPath("$.movimientos[1].saldoDisponible").value(0))
                .andExpect(jsonPath("$.totalCreditos").value(600))
                .andExpect(jsonPath("$.totalDebitos").value(540));
    }

    private void crearCuenta(String numero, String tipo, int saldo) throws Exception {
        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"%s","tipoCuenta":"%s","saldoInicial":%d,"estado":true,"clienteId":"mmontalvo"}"""
                                .formatted(numero, tipo, saldo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoDisponible").value(saldo));
    }
}
