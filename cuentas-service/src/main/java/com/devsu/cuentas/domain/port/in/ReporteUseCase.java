package com.devsu.cuentas.domain.port.in;

import com.devsu.cuentas.domain.model.EstadoCuentaReporte;

import java.time.LocalDate;

public interface ReporteUseCase {

    EstadoCuentaReporte generarEstadoCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
