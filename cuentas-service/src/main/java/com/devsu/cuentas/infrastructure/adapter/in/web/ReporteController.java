package com.devsu.cuentas.infrastructure.adapter.in.web;

import com.devsu.cuentas.domain.exception.DomainValidationException;
import com.devsu.cuentas.domain.port.in.ReporteUseCase;
import com.devsu.cuentas.infrastructure.adapter.in.web.dto.ReporteResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * F4: GET /api/reportes?fecha=2022-02-01,2022-02-10&cliente=mmontalvo
 * El parametro {@code fecha} recibe el rango como dos fechas ISO separadas por coma.
 */
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteUseCase reporteUseCase;

    public ReporteController(ReporteUseCase reporteUseCase) {
        this.reporteUseCase = reporteUseCase;
    }

    @GetMapping
    public ReporteResponse estadoDeCuenta(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) List<LocalDate> fecha,
            @RequestParam("cliente") String cliente) {
        if (fecha.size() != 2) {
            throw new DomainValidationException(
                    "El parametro 'fecha' debe tener el formato fechaInicio,fechaFin (yyyy-MM-dd,yyyy-MM-dd)");
        }
        return WebMapper.toResponse(reporteUseCase.generarEstadoCuenta(cliente, fecha.get(0), fecha.get(1)));
    }
}
