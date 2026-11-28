package com.elcoshop.pedidos.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

	@Bean
	NewTopic shopOrderOk(@Value("${pedidos.topics.order-ok}") String name) {
		return TopicBuilder.name(name).partitions(1).build();
	}

	@Bean
	NewTopic shopOrderKo(@Value("${pedidos.topics.order-ko}") String name) {
		return TopicBuilder.name(name).partitions(1).build();
	}
}
