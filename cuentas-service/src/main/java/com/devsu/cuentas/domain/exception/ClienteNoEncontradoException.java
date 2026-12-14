package com.devsu.cuentas.domain.exception;


public class ClienteNoEncontradoException extends DomainException {

    public ClienteNoEncontradoException(String clienteId) {
        super("No existe el cliente " + clienteId);
    }
}
