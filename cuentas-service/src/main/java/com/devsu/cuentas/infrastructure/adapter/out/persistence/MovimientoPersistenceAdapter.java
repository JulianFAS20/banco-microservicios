package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.domain.exception.CuentaNoEncontradaException;
import com.devsu.cuentas.domain.exception.MovimientoNoEncontradoException;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.domain.port.out.MovimientoRepositoryPort;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.MovimientoEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class MovimientoPersistenceAdapter implements MovimientoRepositoryPort {

    private final MovimientoJpaRepository movimientoJpaRepository;
    private final CuentaJpaRepository cuentaJpaRepository;

    public MovimientoPersistenceAdapter(MovimientoJpaRepository movimientoJpaRepository,
                                        CuentaJpaRepository cuentaJpaRepository) {
        this.movimientoJpaRepository = movimientoJpaRepository;
        this.cuentaJpaRepository = cuentaJpaRepository;
    }

    @Override
    public Movimiento guardar(Movimiento movimiento) {
        MovimientoEntity entity;
        if (movimiento.getId() == null) {
            CuentaEntity cuenta = cuentaJpaRepository.findByNumeroCuenta(movimiento.getNumeroCuenta())
                    .orElseThrow(() -> new CuentaNoEncontradaException(movimiento.getNumeroCuenta()));
            entity = new MovimientoEntity();
            entity.setCuenta(cuenta);
            entity.setFecha(movimiento.getFecha());
        } else {
            entity = movimientoJpaRepository.findWithCuentaById(movimiento.getId())
                    .orElseThrow(() -> new MovimientoNoEncontradoException(movimiento.getId()));
        }
        entity.setTipoMovimiento(movimiento.getTipoMovimiento());
        entity.setValor(movimiento.getValor());
        entity.setSaldo(movimiento.getSaldo());
        return PersistenceMapper.toDomain(movimientoJpaRepository.save(entity));
    }

    @Override
    public Optional<Movimiento> buscarPorId(Long id) {
        return movimientoJpaRepository.findWithCuentaById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Movimiento> buscarUltimoDeCuenta(String numeroCuenta) {
        return movimientoJpaRepository.findFirstByCuenta_NumeroCuentaOrderByFechaDescIdDesc(numeroCuenta)
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Movimiento> listar() {
        return movimientoJpaRepository.findAllWithCuenta().stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public List<Movimiento> listarPorCuenta(String numeroCuenta) {
        return movimientoJpaRepository.findByNumeroCuenta(numeroCuenta).stream()
                .map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public List<Movimiento> listarPorCuentasYFechas(Collection<String> numerosCuenta,
                                                    LocalDateTime desde, LocalDateTime hasta) {
        return movimientoJpaRepository.findByCuentasAndRango(numerosCuenta, desde, hasta).stream()
                .map(PersistenceMapper::toDomain).toList();
    }
}
