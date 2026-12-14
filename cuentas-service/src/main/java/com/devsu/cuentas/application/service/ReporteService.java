package com.devsu.cuentas.application.service;

import com.devsu.cuentas.domain.exception.ClienteNoEncontradoException;
import com.devsu.cuentas.domain.exception.DomainValidationException;
import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.EstadoCuentaReporte;
import com.devsu.cuentas.domain.model.EstadoCuentaReporte.CuentaConMovimientos;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.domain.port.in.ReporteUseCase;
import com.devsu.cuentas.domain.port.out.ClienteSnapshotRepositoryPort;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuentas.domain.port.out.MovimientoRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReporteService implements ReporteUseCase {

    private final ClienteSnapshotRepositoryPort clienteRepository;
    private final CuentaRepositoryPort cuentaRepository;
    private final MovimientoRepositoryPort movimientoRepository;

    public ReporteService(ClienteSnapshotRepositoryPort clienteRepository,
                          CuentaRepositoryPort cuentaRepository,
                          MovimientoRepositoryPort movimientoRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
    }

    /**
     * F4: cuentas del cliente con sus saldos y el detalle de movimientos del rango (ambas fechas
     * inclusivas). Los movimientos se traen en una sola consulta para evitar el problema N+1.
     */
    @Override
    public EstadoCuentaReporte generarEstadoCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null || fechaInicio.isAfter(fechaFin)) {
            throw new DomainValidationException("El rango de fechas es invalido: la fecha inicial debe ser menor o igual a la final");
        }
        ClienteSnapshot cliente = clienteRepository.buscarPorClienteId(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));

        List<Cuenta> cuentas = cuentaRepository.listarPorCliente(clienteId);
        List<String> numeros = cuentas.stream().map(Cuenta::getNumeroCuenta).toList();

        Map<String, List<Movimiento>> movimientosPorCuenta = numeros.isEmpty()
                ? Map.of()
                : movimientoRepository.listarPorCuentasYFechas(numeros,
                                fechaInicio.atStartOfDay(), fechaFin.plusDays(1).atStartOfDay())
                        .stream()
                        .collect(Collectors.groupingBy(Movimiento::getNumeroCuenta));

        List<CuentaConMovimientos> detalle = cuentas.stream()
                .map(cuenta -> new CuentaConMovimientos(cuenta,
                        movimientosPorCuenta.getOrDefault(cuenta.getNumeroCuenta(), List.of())))
                .toList();
        return new EstadoCuentaReporte(cliente, fechaInicio, fechaFin, detalle);
    }
}
