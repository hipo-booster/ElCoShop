package com.elcoshop.pedidos.kafka;

import com.elcoshop.pedidos.model.Pedido;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PedidoEventPublisher {

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final String topicOk;
	private final String topicKo;

	public PedidoEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
			@Value("${pedidos.topics.order-ok}") String topicOk,
			@Value("${pedidos.topics.order-ko}") String topicKo) {
		this.kafkaTemplate = kafkaTemplate;
		this.topicOk = topicOk;
		this.topicKo = topicKo;
	}

	public void orderOk(Pedido p) {
		String json = String.format(
				"{\"pedidoId\":%d,\"clienteId\":%d,\"productoId\":%d,\"cantidad\":%d,\"total\":%s}",
				p.getId(), p.getClienteId(), p.getProductoId(), p.getCantidad(), p.getTotal());
		kafkaTemplate.send(topicOk, String.valueOf(p.getId()), json);
	}

	public void orderKo(Pedido p, String motivo) {
		String json = String.format("{\"clienteId\":%s,\"productoId\":%s,\"motivo\":\"%s\"}",
				p.getClienteId(), p.getProductoId(), motivo);
		kafkaTemplate.send(topicKo, String.valueOf(p.getClienteId()), json);
	}
}
