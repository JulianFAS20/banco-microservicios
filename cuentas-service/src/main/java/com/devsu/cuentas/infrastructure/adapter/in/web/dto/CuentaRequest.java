package com.devsu.cuentas.infrastructure.adapter.in.web.dto;

import com.devsu.cuentas.domain.model.TipoCuenta;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CuentaRequest(
        @NotBlank @Pattern(regexp = "^[0-9]{6,20}$", message = "debe contener entre 6 y 20 digitos") String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal saldoInicial,
        Boolean estado,
        @NotBlank String clienteId) {
}
