package com.devsu.cuentas.domain.exception;


public class CuentaNoEncontradaException extends DomainException {

    public CuentaNoEncontradaException(String numeroCuenta) {
        super("No existe la cuenta " + numeroCuenta);
    }
}
