package com.devsu.clientes.domain.port.in;

import com.devsu.clientes.domain.model.Genero;

/** Actualizacion parcial (PATCH): solo se aplican los campos no nulos. */
public record ActualizarClienteParcialCommand(
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String contrasena,
        Boolean estado) {
}
