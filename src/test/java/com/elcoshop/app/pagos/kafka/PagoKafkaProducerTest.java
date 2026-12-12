package com.elcoshop.app.pagos.kafka;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import com.elcoshop.app.pagos.config.PagosConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoKafkaProducerTest {

    private static final UUID PEDIDO = UUID.fromString("e1197384-74ec-441b-9c46-f3cd5adbddf5");
    private static final String TOPIC_ENVIOS = "pruebas-envios";
    private static final String TOPIC_STOCK = "pruebas-stock";

    @Mock
    private KafkaTemplate<String, String> kafka;

    private final JsonMapper json = JsonMapper.builder().build();
    private PagoKafkaProducer productor;

    @BeforeEach
    void prepararProductor() {
        productor = new PagoKafkaProducer(kafka, json, new PagosConfig(TOPIC_ENVIOS, TOPIC_STOCK));
    }

    @Test
    void publicaLaSolicitudDeEnvioEnElTopicConfigurado() {
        when(kafka.send(eq(TOPIC_ENVIOS), eq(PEDIDO.toString()), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        productor.solicitarEnvio(PEDIDO, "Ana", new BigDecimal("18.75"));

        var mensaje = ArgumentCaptor.forClass(String.class);
        verify(kafka).send(eq(TOPIC_ENVIOS), eq(PEDIDO.toString()), mensaje.capture());
        assertThat(json.readTree(mensaje.getValue())).isEqualTo(json.readTree("""
                {"tipo":"SOLICITAR_ENVIO","pedidoId":"%s","cliente":"Ana","total":18.75}
                """.formatted(PEDIDO)));
    }

    @Test
    void publicaLaCancelacionDeReservaEnElTopicDeStock() {
        when(kafka.send(eq(TOPIC_STOCK), eq(PEDIDO.toString()), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        productor.cancelarReserva(PEDIDO, "PAGO_CANCELADO");

        var mensaje = ArgumentCaptor.forClass(String.class);
        verify(kafka).send(eq(TOPIC_STOCK), eq(PEDIDO.toString()), mensaje.capture());
        assertThat(json.readTree(mensaje.getValue())).isEqualTo(json.readTree("""
                {"tipo":"CANCELAR_RESERVA","pedidoId":"%s","motivo":"PAGO_CANCELADO"}
                """.formatted(PEDIDO)));
    }

    @Test
    void propagaUnFalloDePublicacion() {
        var fallo = new IllegalStateException("Kafka no disponible");
        when(kafka.send(eq(TOPIC_STOCK), eq(PEDIDO.toString()), anyString()))
                .thenReturn(CompletableFuture.failedFuture(fallo));

        assertThatThrownBy(() -> productor.cancelarReserva(PEDIDO, "PAGO_CANCELADO"))
                .isInstanceOf(CompletionException.class)
                .hasCause(fallo);
    }
}
