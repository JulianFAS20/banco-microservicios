package com.devsu.cuentas.domain.exception;

/** Se lanza cuando se viola una invariante del dominio o un parametro es invalido. */
public class DomainValidationException extends DomainException {

    public DomainValidationException(String message) {
        super(message);
    }
}
