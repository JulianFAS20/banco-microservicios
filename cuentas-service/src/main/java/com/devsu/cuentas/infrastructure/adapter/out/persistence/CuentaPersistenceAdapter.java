package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.domain.exception.CuentaNoEncontradaException;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CuentaPersistenceAdapter implements CuentaRepositoryPort {

    private final CuentaJpaRepository jpaRepository;

    public CuentaPersistenceAdapter(CuentaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Cuenta guardar(Cuenta cuenta) {
        CuentaEntity entity = cuenta.getId() == null
                ? new CuentaEntity()
                : jpaRepository.findById(cuenta.getId())
                        .orElseThrow(() -> new CuentaNoEncontradaException(cuenta.getNumeroCuenta()));
        PersistenceMapper.copiar(cuenta, entity);
        return PersistenceMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Cuenta> buscarPorNumero(String numeroCuenta) {
        return jpaRepository.findByNumeroCuenta(numeroCuenta).map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Cuenta> buscarPorNumeroParaActualizar(String numeroCuenta) {
        return jpaRepository.findByNumeroCuentaForUpdate(numeroCuenta).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Cuenta> listar() {
        return jpaRepository.findAllByOrderByNumeroCuentaAsc().stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public List<Cuenta> listarPorCliente(String clienteId) {
        return jpaRepository.findByClienteIdOrderByNumeroCuentaAsc(clienteId).stream()
                .map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public boolean existePorNumero(String numeroCuenta) {
        return jpaRepository.existsByNumeroCuenta(numeroCuenta);
    }
}
