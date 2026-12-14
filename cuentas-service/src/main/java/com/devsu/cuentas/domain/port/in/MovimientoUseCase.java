package com.devsu.cuentas.domain.port.in;

import com.devsu.cuentas.domain.model.Movimiento;

import java.math.BigDecimal;
import java.util.List;

public interface MovimientoUseCase {

    Movimiento registrar(String numeroCuenta, BigDecimal valor);

    List<Movimiento> listar(String numeroCuenta);

    Movimiento obtener(Long id);

    Movimiento actualizar(Long id, BigDecimal nuevoValor);
}
