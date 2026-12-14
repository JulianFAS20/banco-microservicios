package com.devsu.cuentas.application.service;

import com.devsu.cuentas.domain.exception.CuentaNoEncontradaException;
import com.devsu.cuentas.domain.exception.MovimientoNoEncontradoException;
import com.devsu.cuentas.domain.exception.MovimientoNoModificableException;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.domain.port.in.MovimientoUseCase;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuentas.domain.port.out.MovimientoRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MovimientoService implements MovimientoUseCase {

    private final CuentaRepositoryPort cuentaRepository;
    private final MovimientoRepositoryPort movimientoRepository;
    private final Clock clock;

    public MovimientoService(CuentaRepositoryPort cuentaRepository,
                             MovimientoRepositoryPort movimientoRepository,
                             Clock clock) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.clock = clock;
    }

    /**
     * F2/F3: registra el movimiento y actualiza el saldo en la misma transaccion. La cuenta se
     * bloquea (SELECT ... FOR UPDATE) para que dos movimientos concurrentes no lean el mismo saldo.
     */
    @Override
    public Movimiento registrar(String numeroCuenta, BigDecimal valor) {
        Cuenta cuenta = cuentaRepository.buscarPorNumeroParaActualizar(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
        Movimiento movimiento = cuenta.registrarMovimiento(valor, LocalDateTime.now(clock));
        cuentaRepository.guardar(cuenta);
        return movimientoRepository.guardar(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movimiento> listar(String numeroCuenta) {
        return numeroCuenta == null || numeroCuenta.isBlank()
                ? movimientoRepository.listar()
                : movimientoRepository.listarPorCuenta(numeroCuenta);
    }

    @Override
    @Transactional(readOnly = true)
    public Movimiento obtener(Long id) {
        return movimientoRepository.buscarPorId(id).orElseThrow(() -> new MovimientoNoEncontradoException(id));
    }

    @Override
    public Movimiento actualizar(Long id, BigDecimal nuevoValor) {
        Movimiento movimiento = obtener(id);
        Cuenta cuenta = cuentaRepository.buscarPorNumeroParaActualizar(movimiento.getNumeroCuenta())
                .orElseThrow(() -> new CuentaNoEncontradaException(movimiento.getNumeroCuenta()));
        Movimiento ultimo = movimientoRepository.buscarUltimoDeCuenta(cuenta.getNumeroCuenta())
                .orElseThrow(() -> new MovimientoNoEncontradoException(id));
        if (!ultimo.getId().equals(id)) {
            throw new MovimientoNoModificableException(
                    "Solo se puede modificar el ultimo movimiento registrado de la cuenta");
        }
        cuenta.corregirUltimoMovimiento(ultimo, nuevoValor);
        cuentaRepository.guardar(cuenta);
        return movimientoRepository.guardar(ultimo);
    }
}
