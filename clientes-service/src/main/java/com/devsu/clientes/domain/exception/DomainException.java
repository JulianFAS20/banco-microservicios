package com.devsu.clientes.domain.exception;

/** Excepcion base para errores de negocio del dominio. */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
