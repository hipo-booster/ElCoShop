package com.elcoshop.recibos.kafka;

import com.elcoshop.recibos.config.RecibosKafkaProperties;
import com.elcoshop.recibos.model.Recibo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@EnableConfigurationProperties(RecibosKafkaProperties.class)
public class ReciboEventPublisher {

	private static final Logger log = LoggerFactory.getLogger(ReciboEventPublisher.class);
	private final KafkaTemplate<String, String> kafkaTemplate;
	private final JsonMapper jsonMapper;
	private final RecibosKafkaProperties properties;
	private final boolean publishEnabled;

	public ReciboEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
			JsonMapper jsonMapper,
			RecibosKafkaProperties properties,
			@Value("${recibos.kafka.publish-enabled:false}") boolean publishEnabled) {
		this.kafkaTemplate = kafkaTemplate;
		this.jsonMapper = jsonMapper;
		this.properties = properties;
		this.publishEnabled = publishEnabled;
	}

	public void receiptCreated(Recibo recibo) {
		if (!publishEnabled) {
			log.debug("Kafka publish disabled for receipt {}", recibo.getId());
			return;
		}
		ReciboCreado event = new ReciboCreado(
				recibo.getPedidoId(),
				recibo.getClienteId(),
				recibo.getTotal(),
				recibo.getId());
		kafkaTemplate.send(
				properties.receiptCreated(),
				String.valueOf(recibo.getPedidoId()),
				jsonMapper.writeValueAsString(event));
	}

	public record ReciboCreado(java.util.UUID pedidoId, Long clienteId,
			java.math.BigDecimal total, Long reciboId) {
	}
}
