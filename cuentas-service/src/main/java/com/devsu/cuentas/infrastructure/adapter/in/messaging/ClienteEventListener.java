package com.devsu.cuentas.infrastructure.adapter.in.messaging;

import com.devsu.cuentas.domain.port.in.SincronizarClienteUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada: consume los eventos de clientes. Si el procesamiento falla, Spring
 * reintenta segun la configuracion y finalmente el mensaje termina en la cola DLQ.
 */
@Component
public class ClienteEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClienteEventListener.class);

    private final SincronizarClienteUseCase sincronizarCliente;

    public ClienteEventListener(SincronizarClienteUseCase sincronizarCliente) {
        this.sincronizarCliente = sincronizarCliente;
    }

    @RabbitListener(queues = "${app.messaging.queue}")
    public void onClienteEvent(ClienteEventMessage evento) {
        if (evento.clienteId() == null || evento.tipo() == null) {
            throw new AmqpRejectAndDontRequeueException("Evento de cliente invalido: " + evento);
        }
        log.info("Evento {} recibido para clienteId={}", evento.tipo(), evento.clienteId());
        switch (evento.tipo()) {
            case "CREADO", "ACTUALIZADO" -> sincronizarCliente.registrarOActualizar(
                    evento.clienteId(), evento.nombre(), evento.estado(), evento.ocurridoEn());
            case "ELIMINADO" -> sincronizarCliente.darDeBaja(evento.clienteId(), evento.ocurridoEn());
            default -> throw new AmqpRejectAndDontRequeueException("Tipo de evento desconocido: " + evento.tipo());
        }
    }
}
