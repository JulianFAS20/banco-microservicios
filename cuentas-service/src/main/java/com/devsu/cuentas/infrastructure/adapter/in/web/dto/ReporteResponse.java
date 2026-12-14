package com.devsu.cuentas.infrastructure.adapter.in.web.dto;

import com.devsu.cuentas.domain.model.TipoCuenta;
import com.devsu.cuentas.domain.model.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * F4 - Estado de cuenta. Cada fila de movimiento replica los campos del ejemplo del enunciado
 * (fecha, cliente, numeroCuenta, tipo, saldoInicial, estado, movimiento, saldoDisponible).
 */
public record ReporteResponse(
        String clienteId,
        String cliente,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<CuentaReporte> cuentas) {

    public record CuentaReporte(
            String numeroCuenta,
            TipoCuenta tipo,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            boolean estado,
            BigDecimal totalDepositos,
            BigDecimal totalRetiros,
            List<MovimientoReporte> movimientos) {
    }

    public record MovimientoReporte(
            LocalDateTime fecha,
            String cliente,
            String numeroCuenta,
            TipoCuenta tipo,
            BigDecimal saldoInicial,
            boolean estado,
            TipoMovimiento tipoMovimiento,
            BigDecimal movimiento,
            BigDecimal saldoDisponible) {
    }
}
