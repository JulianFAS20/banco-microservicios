package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.ClienteSnapshotEntity;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.CuentaEntity;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.MovimientoEntity;

final class PersistenceMapper {

    private PersistenceMapper() {
    }

    static Cuenta toDomain(CuentaEntity e) {
        return Cuenta.reconstruir(e.getId(), e.getNumeroCuenta(), e.getTipoCuenta(), e.getSaldoInicial(),
                e.getSaldoDisponible(), e.getEstado(), e.getClienteId());
    }

    static void copiar(Cuenta cuenta, CuentaEntity e) {
        e.setNumeroCuenta(cuenta.getNumeroCuenta());
        e.setTipoCuenta(cuenta.getTipoCuenta());
        e.setSaldoInicial(cuenta.getSaldoInicial());
        e.setSaldoDisponible(cuenta.getSaldoDisponible());
        e.setEstado(cuenta.getEstado());
        e.setClienteId(cuenta.getClienteId());
    }

    static Movimiento toDomain(MovimientoEntity e) {
        return Movimiento.reconstruir(e.getId(), e.getCuenta().getNumeroCuenta(), e.getFecha(),
                e.getTipoMovimiento(), e.getValor(), e.getSaldo());
    }

    static ClienteSnapshot toDomain(ClienteSnapshotEntity e) {
        return new ClienteSnapshot(e.getClienteId(), e.getNombre(), e.getEstado(), e.getUltimaActualizacion());
    }

    static void copiar(ClienteSnapshot snapshot, ClienteSnapshotEntity e) {
        e.setClienteId(snapshot.getClienteId());
        e.setNombre(snapshot.getNombre());
        e.setEstado(snapshot.estaActivo());
        e.setUltimaActualizacion(snapshot.getUltimaActualizacion());
    }
}
