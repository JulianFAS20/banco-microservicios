package com.devsu.cuentas.domain.port.out;

import com.devsu.cuentas.domain.model.Movimiento;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepositoryPort {

    Movimiento guardar(Movimiento movimiento);

    Optional<Movimiento> buscarPorId(Long id);

    Optional<Movimiento> buscarUltimoDeCuenta(String numeroCuenta);

    List<Movimiento> listar();

    List<Movimiento> listarPorCuenta(String numeroCuenta);

    /** Movimientos de varias cuentas en [desde, hasta), en una sola consulta. */
    List<Movimiento> listarPorCuentasYFechas(Collection<String> numerosCuenta, LocalDateTime desde, LocalDateTime hasta);
}
