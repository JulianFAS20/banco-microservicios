package com.devsu.clientes.infrastructure.adapter.out.messaging;

import java.time.Instant;

/** Contrato del mensaje publicado en RabbitMQ (lo que viaja por la red). */
public record ClienteEventMessage(String tipo, String clienteId, String nombre, boolean estado, Instant ocurridoEn) {
}
