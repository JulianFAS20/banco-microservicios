package com.devsu.cuentas.domain.exception;

/** F3: el movimiento dejaria la cuenta con saldo negativo. */
public class SaldoNoDisponibleException extends DomainException {

    public static final String MENSAJE = "Saldo no disponible";

    public SaldoNoDisponibleException() {
        super(MENSAJE);
    }
}
