package com.devsu.cuentas.domain.exception;


public class MovimientoNoEncontradoException extends DomainException {

    public MovimientoNoEncontradoException(Long id) {
        super("No existe el movimiento " + id);
    }
}
