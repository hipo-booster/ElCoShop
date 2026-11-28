package com.elcoshop.pedidos.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoEventListener {

	private static final Logger log = LoggerFactory.getLogger(PedidoEventListener.class);

	@KafkaListener(topics = "${pedidos.topics.order-ok}")
	public void onOrderOk(String message) {
		log.info("SHOP_ORDER_OK recibido: {}", message);
	}

	@KafkaListener(topics = "${pedidos.topics.order-ko}")
	public void onOrderKo(String message) {
		log.warn("SHOP_ORDER_KO recibido: {}", message);
	}
}
