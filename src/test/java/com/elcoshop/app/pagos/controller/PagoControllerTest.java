package com.elcoshop.app.pagos.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.elcoshop.app.pagos.model.SolicitudPago;
import com.elcoshop.app.pagos.model.SolicitudPago.Linea;
import com.elcoshop.app.pagos.service.PagoRechazadoException;
import com.elcoshop.app.pagos.service.PagoRechazadoException.Motivo;
import com.elcoshop.app.pagos.service.PagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PagoControllerTest {

    private static final UUID PEDIDO = UUID.fromString("e1197384-74ec-441b-9c46-f3cd5adbddf5");
    private static final UUID TARJETA = UUID.fromString("31d48459-38f7-4bc8-8da2-fcbd27c31361");
    private static final SolicitudPago SOLICITUD =
            new SolicitudPago("Ana", TARJETA, List.of(new Linea(2, new BigDecimal("9.75"))));
    private static final String CUERPO = """
            {
                "cliente": "Ana",
                "tarjetaToken": "%s",
                "lineas": [{"cantidad": 2, "precioUnitario": 9.75}]
            }
            """.formatted(TARJETA);

    @Mock
    private PagoService servicio;

    private MockMvc mvc;

    @BeforeEach
    void prepararControlador() {
        mvc = MockMvcBuilders.standaloneSetup(new PagoController(servicio)).build();
    }

    @Test
    void putDevuelveElPedidoYElTotalConEstado201() throws Exception {
        when(servicio.realizarPago(PEDIDO, SOLICITUD)).thenReturn(new BigDecimal("19.50"));

        mvc.perform(put("/pagos/{pedidoId}", PEDIDO).contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pedidoId").value(PEDIDO.toString()))
                .andExpect(jsonPath("$.total").value(19.5));
    }

    @ParameterizedTest
    @CsvSource({"PAGO_DUPLICADO, 409", "SIN_TARJETA, 422", "SOLICITUD_INVALIDA, 400"})
    void putTraduceLosRechazosDelServicio(Motivo motivo, int estado) throws Exception {
        when(servicio.realizarPago(PEDIDO, SOLICITUD)).thenThrow(new PagoRechazadoException(motivo, "Rechazado"));

        mvc.perform(put("/pagos/{pedidoId}", PEDIDO).contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().is(estado));
    }

    @Test
    void putRechazaUnIdentificadorInvalidoSinInvocarElServicio() throws Exception {
        mvc.perform(put("/pagos/{pedidoId}", "no-es-uuid").contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(servicio);
    }

    @ParameterizedTest
    @CsvSource({"true, 204", "false, 404"})
    void deleteDevuelveElEstadoSegunExistaElPago(boolean cancelado, int estado) throws Exception {
        when(servicio.cancelarPago(PEDIDO)).thenReturn(cancelado);

        mvc.perform(delete("/pagos/{pedidoId}", PEDIDO))
                .andExpect(status().is(estado));
    }
}
