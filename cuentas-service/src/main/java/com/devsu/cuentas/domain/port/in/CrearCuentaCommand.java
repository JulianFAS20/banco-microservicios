package com.devsu.cuentas.domain.port.in;

import com.devsu.cuentas.domain.model.TipoCuenta;

import java.math.BigDecimal;

public record CrearCuentaCommand(String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                                 Boolean estado, String clienteId) {
}
