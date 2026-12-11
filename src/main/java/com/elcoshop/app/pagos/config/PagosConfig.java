package com.elcoshop.app.pagos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "pagos.kafka")
public record PagosConfig(
        @DefaultValue("envios") String topicEnvios,
        @DefaultValue("stock") String topicStock) {
}
