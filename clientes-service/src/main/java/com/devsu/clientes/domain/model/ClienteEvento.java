package com.devsu.clientes.domain.model;

import java.time.Instant;

/**
 * Evento de dominio que se publica cuando un cliente cambia, para que otros servicios
 * mantengan su copia local sincronizada.
 */
public record ClienteEvento(TipoEvento tipo, String clienteId, String nombre, boolean estado, Instant ocurridoEn) {

    public enum TipoEvento {
        CREADO,
        ACTUALIZADO,
        ELIMINADO
    }

    public static ClienteEvento de(TipoEvento tipo, Cliente cliente) {
        return new ClienteEvento(tipo, cliente.getClienteId(), cliente.getNombre(), cliente.getEstado(), Instant.now());
    }
}
