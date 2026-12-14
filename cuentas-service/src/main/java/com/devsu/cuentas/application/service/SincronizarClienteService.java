package com.devsu.cuentas.application.service;

import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.port.in.SincronizarClienteUseCase;
import com.devsu.cuentas.domain.port.out.ClienteSnapshotRepositoryPort;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Mantiene la copia local de clientes. Es idempotente: reprocesar un evento deja el mismo estado,
 * y un evento mas antiguo que la ultima actualizacion conocida se ignora (llegada desordenada).
 */
@Service
@Transactional
public class SincronizarClienteService implements SincronizarClienteUseCase {

    private static final Logger log = LoggerFactory.getLogger(SincronizarClienteService.class);

    private final ClienteSnapshotRepositoryPort clienteRepository;
    private final CuentaRepositoryPort cuentaRepository;

    public SincronizarClienteService(ClienteSnapshotRepositoryPort clienteRepository,
                                     CuentaRepositoryPort cuentaRepository) {
        this.clienteRepository = clienteRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    public void registrarOActualizar(String clienteId, String nombre, boolean estado, Instant ocurridoEn) {
        Optional<ClienteSnapshot> existente = clienteRepository.buscarPorClienteId(clienteId);
        if (existente.isEmpty()) {
            clienteRepository.guardar(new ClienteSnapshot(clienteId, nombre, estado, ocurridoEn));
            return;
        }
        ClienteSnapshot snapshot = existente.get();
        if (!snapshot.debeAplicarEventoDe(ocurridoEn)) {
            log.warn("Evento desactualizado ignorado para clienteId={}", clienteId);
            return;
        }
        snapshot.actualizar(nombre, estado, ocurridoEn);
        clienteRepository.guardar(snapshot);
    }

    @Override
    public void darDeBaja(String clienteId, Instant ocurridoEn) {
        clienteRepository.buscarPorClienteId(clienteId).ifPresent(snapshot -> {
            snapshot.darDeBaja(ocurridoEn);
            clienteRepository.guardar(snapshot);
        });
        for (Cuenta cuenta : cuentaRepository.listarPorCliente(clienteId)) {
            cuenta.desactivar();
            cuentaRepository.guardar(cuenta);
        }
    }
}
