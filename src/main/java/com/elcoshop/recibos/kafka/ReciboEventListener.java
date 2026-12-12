package com.elcoshop.recibos.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.elcoshop.recibos.model.Recibo;
import com.elcoshop.recibos.repository.ReciboRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReciboEventListener {

	private final ReciboRepository repository;
	private final ReciboEventPublisher publisher;
	private final JsonMapper jsonMapper;

	public ReciboEventListener(ReciboRepository repository,
			ReciboEventPublisher publisher,
			JsonMapper jsonMapper) {
		this.repository = repository;
		this.publisher = publisher;
		this.jsonMapper = jsonMapper;
	}

	@KafkaListener(topics = "${recibos.kafka.payment-ok}")
	public void onPaymentOk(String message) {
		PagoOk event = jsonMapper.readValue(message, PagoOk.class);
		if (repository.findByPedidoId(event.pedidoId()).isPresent()) {
			return;
		}
		Recibo recibo = new Recibo();
		recibo.setPedidoId(event.pedidoId());
		recibo.setClienteId(event.clienteId());
		recibo.setTotal(event.total());
		recibo.setEstado("EMITIDO");
		recibo.setFecha(LocalDateTime.now());
		recibo = repository.save(recibo);
		publisher.receiptCreated(recibo);
	}

	public record PagoOk(UUID pedidoId, Long clienteId, BigDecimal total) {
	}
}
