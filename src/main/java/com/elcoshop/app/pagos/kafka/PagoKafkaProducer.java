package com.elcoshop.app.pagos.kafka;

import java.math.BigDecimal;
import java.util.UUID;

import com.elcoshop.app.pagos.config.PagosConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@EnableConfigurationProperties(PagosConfig.class)
public class PagoKafkaProducer {

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final PagosConfig config;

    public PagoKafkaProducer(KafkaTemplate<String, String> kafka, JsonMapper json, PagosConfig config) {
        this.kafka = kafka;
        this.json = json;
        this.config = config;
    }

    public void solicitarEnvio(UUID pedidoId, String cliente, BigDecimal total) {
        publicar(config.topicEnvios(), pedidoId, new SolicitudEnvio("SOLICITAR_ENVIO", pedidoId, cliente, total));
    }

    public void cancelarReserva(UUID pedidoId, String motivo) {
        publicar(config.topicStock(), pedidoId, new CancelacionReserva("CANCELAR_RESERVA", pedidoId, motivo));
    }

    private void publicar(String topic, UUID pedidoId, Object evento) {
        kafka.send(topic, pedidoId.toString(), json.writeValueAsString(evento)).join();
    }

    public record SolicitudEnvio(String tipo, UUID pedidoId, String cliente, BigDecimal total) {
    }

    public record CancelacionReserva(String tipo, UUID pedidoId, String motivo) {
    }
}
