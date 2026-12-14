package com.devsu.clientes.domain.exception;

public class ClienteNoEncontradoException extends DomainException {

    public ClienteNoEncontradoException(String clienteId) {
        super("No existe un cliente con clienteId '" + clienteId + "'");
    }
}
