package com.devsu.cuentas.domain.model;

import java.time.LocalDate;
import java.util.List;

/** Modelo de lectura del reporte "Estado de cuenta" de un cliente en un rango de fechas. */
public record EstadoCuentaReporte(
        ClienteSnapshot cliente,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<CuentaConMovimientos> cuentas) {

    public record CuentaConMovimientos(Cuenta cuenta, List<Movimiento> movimientos) {
    }
}
