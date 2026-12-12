package com.elcoshop.recibos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "recibos.kafka")
public record RecibosKafkaProperties(
		@DefaultValue("SHOP_PAYMENT_OK") String paymentOk,
		@DefaultValue("SHOP_RECEIPT_CREATED") String receiptCreated) {
}
