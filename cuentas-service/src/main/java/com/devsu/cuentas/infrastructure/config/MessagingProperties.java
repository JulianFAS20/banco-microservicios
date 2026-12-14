package com.devsu.cuentas.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.messaging")
public record MessagingProperties(String exchange, String queue, String routingKey,
                                  String deadLetterExchange, String deadLetterQueue) {
}
