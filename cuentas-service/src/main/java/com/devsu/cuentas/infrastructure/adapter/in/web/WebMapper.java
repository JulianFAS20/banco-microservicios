package com.devsu.cuentas.infrastructure.adapter.in.web;

import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.EstadoCuentaReporte;
import com.devsu.cuentas.domain.model.EstadoCuentaReporte.CuentaConMovimientos;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.CuentaResponse;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.MovimientoResponse;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.ReporteResponse;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.ReporteResponse.CuentaReporte;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.ReporteResponse.MovimientoReporte;

import java.math.BigDecimal;
import java.util.List;

final class WebMapper {

    private WebMapper() {
    }

    static CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(c.getNumeroCuenta(), c.getTipoCuenta(), c.getSaldoInicial(),
                c.getSaldoDisponible(), c.getEstado(), c.getClienteId());
    }

    static MovimientoResponse toResponse(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getFecha(), m.getNumeroCuenta(), m.getTipoMovimiento(),
                m.getValor(), m.getSaldo());
    }

    static ReporteResponse toResponse(EstadoCuentaReporte reporte) {
        String nombreCliente = reporte.cliente().getNombre();
        List<CuentaReporte> cuentas = reporte.cuentas().stream()
                .map(detalle -> toCuentaReporte(detalle, nombreCliente))
                .toList();
        return new ReporteResponse(reporte.cliente().getClienteId(), nombreCliente,
                reporte.fechaInicio(), reporte.fechaFin(), cuentas);
    }

    private static CuentaReporte toCuentaReporte(CuentaConMovimientos detalle, String nombreCliente) {
        Cuenta cuenta = detalle.cuenta();
        List<MovimientoReporte> movimientos = detalle.movimientos().stream()
                .map(m -> new MovimientoReporte(m.getFecha(), nombreCliente, cuenta.getNumeroCuenta(),
                        cuenta.getTipoCuenta(), cuenta.getSaldoInicial(), cuenta.getEstado(),
                        m.getTipoMovimiento(), m.getValor(), m.getSaldo()))
                .toList();
        BigDecimal depositos = detalle.movimientos().stream().map(Movimiento::getValor)
                .filter(v -> v.signum() > 0).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal retiros = detalle.movimientos().stream().map(Movimiento::getValor)
                .filter(v -> v.signum() < 0).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getTipoCuenta(), cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(), cuenta.getEstado(), depositos, retiros, movimientos);
    }
}
