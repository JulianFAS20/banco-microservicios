package com.devsu.cuentas.domain.model;

import java.time.Instant;

/**
 * Copia local minima de un cliente, alimentada por los eventos del microservicio de clientes.
 * Permite validar y reportar sin llamadas sincronas entre servicios.
 */
public class ClienteSnapshot {

    private final String clienteId;
    private String nombre;
    private boolean estado;
    private Instant ultimaActualizacion;

    public ClienteSnapshot(String clienteId, String nombre, boolean estado, Instant ultimaActualizacion) {
        this.clienteId = clienteId;
        this.nombre = nombre;
        this.estado = estado;
        this.ultimaActualizacion = ultimaActualizacion;
    }

    /** Un evento solo se aplica si no es anterior a la ultima actualizacion conocida. */
    public boolean debeAplicarEventoDe(Instant instante) {
        return ultimaActualizacion == null || instante == null || !instante.isBefore(ultimaActualizacion);
    }

    public void actualizar(String nuevoNombre, boolean nuevoEstado, Instant instante) {
        this.nombre = nuevoNombre;
        this.estado = nuevoEstado;
        this.ultimaActualizacion = instante;
    }

    public void darDeBaja(Instant instante) {
        this.estado = false;
        this.ultimaActualizacion = instante;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean estaActivo() {
        return estado;
    }

    public Instant getUltimaActualizacion() {
        return ultimaActualizacion;
    }
}
