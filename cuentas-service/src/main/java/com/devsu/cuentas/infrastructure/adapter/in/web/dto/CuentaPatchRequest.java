package com.devsu.cuentas.infrastructure.adapter.in.web.dto;

import com.devsu.cuentas.domain.model.TipoCuenta;

public record CuentaPatchRequest(TipoCuenta tipoCuenta, Boolean estado) {
}
