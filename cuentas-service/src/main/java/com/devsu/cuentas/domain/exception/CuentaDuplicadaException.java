package com.devsu.cuentas.domain.exception;


public class CuentaDuplicadaException extends DomainException {

    public CuentaDuplicadaException(String numeroCuenta) {
        super("Ya existe la cuenta " + numeroCuenta);
    }
}
