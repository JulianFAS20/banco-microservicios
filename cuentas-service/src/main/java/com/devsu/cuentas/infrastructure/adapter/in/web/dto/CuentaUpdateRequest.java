package com.devsu.cuentas.infrastructure.adapter.in.web.dto;

import com.devsu.cuentas.domain.model.TipoCuenta;
import jakarta.validation.constraints.NotNull;

/** PUT: el numero, el cliente y el saldo inicial no son modificables. */
public record CuentaUpdateRequest(@NotNull TipoCuenta tipoCuenta, @NotNull Boolean estado) {
}
