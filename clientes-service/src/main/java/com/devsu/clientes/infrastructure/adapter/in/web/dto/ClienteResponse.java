package com.devsu.clientes.infrastructure.adapter.in.web.dto;

import com.devsu.clientes.domain.model.Genero;

/** Respuesta publica del cliente. Nunca expone la contrasena. */
public record ClienteResponse(
        String clienteId,
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean estado) {
}
