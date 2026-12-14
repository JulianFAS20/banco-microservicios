package com.devsu.cuentas.domain.exception;


public class CuentaInactivaException extends DomainException {

    public CuentaInactivaException(String numeroCuenta) {
        super("La cuenta " + numeroCuenta + " esta inactiva");
    }
}
