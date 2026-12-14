package com.devsu.cuentas.domain.model;

import java.math.BigDecimal;

public enum TipoMovimiento {
    DEPOSITO,
    RETIRO;

    /** El tipo se deriva del signo del valor: positivo = deposito, negativo = retiro. */
    public static TipoMovimiento desdeValor(BigDecimal valor) {
        return valor.signum() >= 0 ? DEPOSITO : RETIRO;
    }
}
