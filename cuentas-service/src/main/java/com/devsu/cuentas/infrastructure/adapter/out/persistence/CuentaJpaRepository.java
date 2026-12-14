package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CuentaJpaRepository extends JpaRepository<CuentaEntity, Long> {

    Optional<CuentaEntity> findByNumeroCuenta(String numeroCuenta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CuentaEntity c where c.numeroCuenta = :numeroCuenta")
    Optional<CuentaEntity> findByNumeroCuentaForUpdate(@Param("numeroCuenta") String numeroCuenta);

    List<CuentaEntity> findByClienteIdOrderByNumeroCuentaAsc(String clienteId);

    List<CuentaEntity> findAllByOrderByNumeroCuentaAsc();

    boolean existsByNumeroCuenta(String numeroCuenta);
}
