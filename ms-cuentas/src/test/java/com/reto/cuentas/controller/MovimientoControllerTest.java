package com.reto.cuentas.controller;

import com.reto.cuentas.domain.TipoMovimiento;
import com.reto.cuentas.dto.MovimientoDtos.MovimientoResponse;
import com.reto.cuentas.exception.SaldoNoDisponibleException;
import com.reto.cuentas.service.MovimientoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas unitarias del endpoint /api/movimientos (capa web aislada). */
@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoService movimientoService;

    @Test
    void registrarMovimientoRetorna201() throws Exception {
        given(movimientoService.registrar(any())).willReturn(new MovimientoResponse(1L, LocalDateTime.now(),
                "478758", TipoMovimiento.RETIRO, new BigDecimal("-575"), new BigDecimal("1425"), "Retiro de 575"));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"478758","valor":-575}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(1425))
                .andExpect(jsonPath("$.tipoMovimiento").value("RETIRO"))
                .andExpect(jsonPath("$.descripcion").value("Retiro de 575"));
    }

    @Test
    void movimientoSinSaldoRetorna422ConMensajeSaldoNoDisponible() throws Exception {
        given(movimientoService.registrar(any())).willThrow(new SaldoNoDisponibleException());

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"495878","valor":-1000}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }

    @Test
    void movimientoSinValorRetorna400() throws Exception {
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"478758"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("valor: El valor es obligatorio"));
    }
}
