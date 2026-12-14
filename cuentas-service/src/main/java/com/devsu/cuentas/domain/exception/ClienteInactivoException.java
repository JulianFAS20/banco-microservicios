package com.devsu.cuentas.domain.exception;


public class ClienteInactivoException extends DomainException {

    public ClienteInactivoException(String clienteId) {
        super("El cliente " + clienteId + " esta inactivo");
    }
}
