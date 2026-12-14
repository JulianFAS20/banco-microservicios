package com.devsu.clientes.domain.port.in;

import com.devsu.clientes.domain.model.DatosPersonales;

/** Reemplazo completo (PUT). La contrasena es opcional: si llega, se cambia. */
public record ActualizarClienteCommand(DatosPersonales datosPersonales, String contrasena, boolean estado) {
}
