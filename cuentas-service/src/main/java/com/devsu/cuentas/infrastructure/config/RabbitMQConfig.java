package com.devsu.cuentas.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologia RabbitMQ del consumidor:
 * clientes.exchange (topic) --cliente.*--> cuentas.clientes.queue --(rechazo)--> DLX --> DLQ
 */
@Configuration
@EnableConfigurationProperties(MessagingProperties.class)
public class RabbitMQConfig {

    @Bean
    TopicExchange clientesExchange(MessagingProperties p) {
        return new TopicExchange(p.exchange(), true, false);
    }

    @Bean
    FanoutExchange deadLetterExchange(MessagingProperties p) {
        return new FanoutExchange(p.deadLetterExchange(), true, false);
    }

    @Bean
    Queue clientesQueue(MessagingProperties p) {
        return QueueBuilder.durable(p.queue())
                .deadLetterExchange(p.deadLetterExchange())
                .build();
    }

    @Bean
    Queue deadLetterQueue(MessagingProperties p) {
        return QueueBuilder.durable(p.deadLetterQueue()).build();
    }

    @Bean
    Binding clientesBinding(Queue clientesQueue, TopicExchange clientesExchange, MessagingProperties p) {
        return BindingBuilder.bind(clientesQueue).to(clientesExchange).with(p.routingKey());
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, FanoutExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
