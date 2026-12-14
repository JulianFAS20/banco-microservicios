package com.devsu.clientes.domain.port.in;

import com.devsu.clientes.domain.model.DatosPersonales;

public record CrearClienteCommand(String clienteId, DatosPersonales datosPersonales, String contrasena, Boolean estado) {
}
