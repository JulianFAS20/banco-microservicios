package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    @Query("select m from MovimientoEntity m join fetch m.cuenta where m.id = :id")
    Optional<MovimientoEntity> findWithCuentaById(@Param("id") Long id);

    @Query("select m from MovimientoEntity m join fetch m.cuenta order by m.fecha desc, m.id desc")
    List<MovimientoEntity> findAllWithCuenta();

    @Query("""
            select m from MovimientoEntity m join fetch m.cuenta c
            where c.numeroCuenta = :numeroCuenta
            order by m.fecha desc, m.id desc""")
    List<MovimientoEntity> findByNumeroCuenta(@Param("numeroCuenta") String numeroCuenta);

    @Query("""
            select m from MovimientoEntity m join fetch m.cuenta c
            where c.numeroCuenta in :numeros and m.fecha >= :desde and m.fecha < :hasta
            order by c.numeroCuenta asc, m.fecha asc, m.id asc""")
    List<MovimientoEntity> findByCuentasAndRango(@Param("numeros") Collection<String> numeros,
                                                 @Param("desde") LocalDateTime desde,
                                                 @Param("hasta") LocalDateTime hasta);

    Optional<MovimientoEntity> findFirstByCuenta_NumeroCuentaOrderByFechaDescIdDesc(String numeroCuenta);
}
