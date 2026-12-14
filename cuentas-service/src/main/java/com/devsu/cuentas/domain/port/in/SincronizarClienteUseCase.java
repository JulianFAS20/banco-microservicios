package com.devsu.cuentas.domain.port.in;

import java.time.Instant;

/** Aplica los eventos publicados por el microservicio de clientes. */
public interface SincronizarClienteUseCase {

    void registrarOActualizar(String clienteId, String nombre, boolean estado, Instant ocurridoEn);

    void darDeBaja(String clienteId, Instant ocurridoEn);
}
