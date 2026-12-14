package com.devsu.clientes.domain.port.in;

import com.devsu.clientes.domain.model.Cliente;

import java.util.List;

/** Casos de uso del agregado Cliente (puerto de entrada). */
public interface ClienteUseCase {

    Cliente crear(CrearClienteCommand command);

    List<Cliente> listar();

    Cliente obtener(String clienteId);

    Cliente actualizar(String clienteId, ActualizarClienteCommand command);

    Cliente actualizarParcialmente(String clienteId, ActualizarClienteParcialCommand command);

    void eliminar(String clienteId);
}
