package com.elcoshop.app.pagos.service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.elcoshop.app.pagos.kafka.PagoKafkaProducer;
import com.elcoshop.app.pagos.model.SolicitudPago;
import com.elcoshop.app.pagos.model.SolicitudPago.Linea;
import com.elcoshop.app.pagos.repositorio.PagoRepositorio;
import com.elcoshop.app.pagos.service.PagoRechazadoException.Motivo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    private static final UUID PEDIDO = UUID.fromString("e1197384-74ec-441b-9c46-f3cd5adbddf5");
    private static final UUID TARJETA = UUID.fromString("31d48459-38f7-4bc8-8DA2-fcbd27c31361");
    private static final String CLIENTE = "Cliente de prueba";

    @Mock
    private PagoRepositorio repositorio;

    @Mock
    private PagoKafkaProducer eventos;

    @InjectMocks
    private PagoService servicio;

    @Test
    void calculaElTotalYRegistraElPagoAntesDeSolicitarElEnvio() {
        var solicitud = new SolicitudPago(CLIENTE, TARJETA, List.of(linea(2, "10.25"), linea(3, "2.5")));
        var total = new BigDecimal("28.00");

        assertThat(servicio.realizarPago(PEDIDO, solicitud)).isEqualTo(total);

        var orden = inOrder(repositorio, eventos);
        orden.verify(repositorio).registrarPago(PEDIDO, CLIENTE, TARJETA, total);
        orden.verify(eventos).solicitarEnvio(PEDIDO, CLIENTE, total);
    }

    @Test
    void rechazaUnPagoDuplicadoSinPublicarEventos() {
        when(repositorio.existsById(PEDIDO)).thenReturn(true);
        var solicitud = new SolicitudPago(CLIENTE, TARJETA, List.of(linea(1, "10.00")));

        compruebaRechazo(solicitud, Motivo.PAGO_DUPLICADO);

        verifyNoInteractions(eventos);
    }

    @Test
    void cancelaLaReservaSiNoHayTarjetaSinRegistrarElPago() {
        var solicitud = new SolicitudPago(CLIENTE, null, List.of(linea(1, "10.00")));

        compruebaRechazo(solicitud, Motivo.SIN_TARJETA);

        verify(eventos).cancelarReserva(PEDIDO, "SIN_TARJETA");
        verifyNoMoreInteractions(eventos);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("solicitudesInvalidas")
    void rechazaSolicitudesInvalidasSinPublicarEventos(String caso, SolicitudPago solicitud) {
        compruebaRechazo(solicitud, Motivo.SOLICITUD_INVALIDA);

        verifyNoInteractions(eventos);
    }

    @Test
    void alEliminarElPagoCancelaLaReserva() {
        when(repositorio.eliminarPago(PEDIDO)).thenReturn(1);

        assertThat(servicio.cancelarPago(PEDIDO)).isTrue();

        var orden = inOrder(repositorio, eventos);
        orden.verify(repositorio).eliminarPago(PEDIDO);
        orden.verify(eventos).cancelarReserva(PEDIDO, "PAGO_CANCELADO");
    }

    @Test
    void siNoExisteElPagoNoPublicaLaCancelacion() {
        when(repositorio.eliminarPago(PEDIDO)).thenReturn(0);

        assertThat(servicio.cancelarPago(PEDIDO)).isFalse();

        verify(repositorio).eliminarPago(PEDIDO);
        verifyNoInteractions(eventos);
    }

    private void compruebaRechazo(SolicitudPago solicitud, Motivo motivo) {
        var error = assertThrows(PagoRechazadoException.class,
                () -> servicio.realizarPago(PEDIDO, solicitud));

        assertThat(error.motivo()).isEqualTo(motivo);
        verify(repositorio).existsById(PEDIDO);
        verifyNoMoreInteractions(repositorio);
    }

    private static Stream<Arguments> solicitudesInvalidas() {
        var lineasValidas = List.of(linea(1, "10.00"));
        return Stream.of(
                Arguments.of("Cliente nulo", new SolicitudPago(null, TARJETA, lineasValidas)),
                Arguments.of("Cliente en blanco", new SolicitudPago("  ", TARJETA, lineasValidas)),
                Arguments.of("Cliente demasiado largo", new SolicitudPago("a".repeat(256), TARJETA, lineasValidas)),
                solicitudConLineas("Lista nula", null),
                solicitudConLineas("Lista vacia", List.of()),
                solicitudConLineas("Linea nula", Collections.singletonList(null)),
                solicitudConLineas("Cantidad cero", List.of(linea(0, "10.00"))),
                solicitudConLineas("Cantidad negativa", List.of(linea(-1, "10.00"))),
                solicitudConLineas("Precio nulo", List.of(new Linea(1, null))),
                solicitudConLineas("Precio negativo", List.of(linea(1, "-0.01"))),
                solicitudConLineas("Precio con tres decimales", List.of(linea(1, "1.001"))),
                solicitudConLineas("Total fuera de limite", List.of(linea(2, "99999999999999999.99"))));
    }

    private static Arguments solicitudConLineas(String caso, List<Linea> lineas) {
        return Arguments.of(caso, new SolicitudPago(CLIENTE, TARJETA, lineas));
    }

    private static Linea linea(int cantidad, String precio) {
        return new Linea(cantidad, new BigDecimal(precio));
    }
}
