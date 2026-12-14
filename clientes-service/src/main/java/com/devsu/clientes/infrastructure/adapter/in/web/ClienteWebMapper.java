package com.devsu.clientes.infrastructure.adapter.in.web;

import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.model.DatosPersonales;
import com.devsu.clientes.domain.port.in.ActualizarClienteCommand;
import com.devsu.clientes.domain.port.in.ActualizarClienteParcialCommand;
import com.devsu.clientes.domain.port.in.CrearClienteCommand;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClientePatchRequest;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteRequest;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteResponse;
import com.devsu.clientes.infrastructure.adapter.in.web.dto.ClienteUpdateRequest;

final class ClienteWebMapper {

    private ClienteWebMapper() {
    }

    static CrearClienteCommand toCommand(ClienteRequest request) {
        return new CrearClienteCommand(
                request.clienteId(),
                new DatosPersonales(request.nombre(), request.genero(), request.edad(),
                        request.identificacion(), request.direccion(), request.telefono()),
                request.contrasena(),
                request.estado());
    }

    static ActualizarClienteCommand toCommand(ClienteUpdateRequest request) {
        return new ActualizarClienteCommand(
                new DatosPersonales(request.nombre(), request.genero(), request.edad(),
                        request.identificacion(), request.direccion(), request.telefono()),
                request.contrasena(),
                request.estado());
    }

    static ActualizarClienteParcialCommand toCommand(ClientePatchRequest request) {
        return new ActualizarClienteParcialCommand(request.nombre(), request.genero(), request.edad(),
                request.identificacion(), request.direccion(), request.telefono(),
                request.contrasena(), request.estado());
    }

    static ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(cliente.getClienteId(), cliente.getNombre(), cliente.getGenero(),
                cliente.getEdad(), cliente.getIdentificacion(), cliente.getDireccion(),
                cliente.getTelefono(), cliente.getEstado());
    }
}
