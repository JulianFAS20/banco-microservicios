package com.devsu.clientes.infrastructure.adapter.out.messaging;

import com.devsu.clientes.domain.model.ClienteEvento;
import com.devsu.clientes.domain.port.out.ClienteEventPublisherPort;
import com.devsu.clientes.infrastructure.config.MessagingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Locale;

/**
 * Publica los eventos de cliente en RabbitMQ. Si hay una transaccion activa, el envio se hace
 * despues del commit: asi nunca se anuncia un cambio que termino en rollback.
 */
@Component
public class RabbitClienteEventPublisher implements ClienteEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(RabbitClienteEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final MessagingProperties properties;

    public RabbitClienteEventPublisher(RabbitTemplate rabbitTemplate, MessagingProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    @Override
    public void publicar(ClienteEvento evento) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(evento);
                }
            });
        } else {
            enviar(evento);
        }
    }

    private void enviar(ClienteEvento evento) {
        String routingKey = "cliente." + evento.tipo().name().toLowerCase(Locale.ROOT);
        ClienteEventMessage mensaje = new ClienteEventMessage(
                evento.tipo().name(), evento.clienteId(), evento.nombre(), evento.estado(), evento.ocurridoEn());
        try {
            rabbitTemplate.convertAndSend(properties.exchange(), routingKey, mensaje);
            log.info("Evento {} publicado para clienteId={}", evento.tipo(), evento.clienteId());
        } catch (RuntimeException ex) {
            // El cambio ya fue confirmado en BD; se registra para reintento/conciliacion (ver patron Outbox en README).
            log.error("No se pudo publicar el evento {} para clienteId={}", evento.tipo(), evento.clienteId(), ex);
        }
    }
}
