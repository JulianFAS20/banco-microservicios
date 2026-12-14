package com.devsu.clientes.domain.port.out;

import com.devsu.clientes.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepositoryPort {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorClienteId(String clienteId);

    List<Cliente> listar();

    boolean existePorClienteId(String clienteId);

    boolean existePorIdentificacion(String identificacion);

    void eliminar(Cliente cliente);
}
