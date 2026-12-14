package com.devsu.cuentas.infrastructure.adapter.in.messaging;

import java.time.Instant;

/** Contrato del mensaje que publica el microservicio de clientes. */
public record ClienteEventMessage(String tipo, String clienteId, String nombre, boolean estado, Instant ocurridoEn) {
}
