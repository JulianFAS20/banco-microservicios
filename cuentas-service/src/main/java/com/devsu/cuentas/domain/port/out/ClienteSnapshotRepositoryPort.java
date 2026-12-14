package com.devsu.cuentas.domain.port.out;

import com.devsu.cuentas.domain.model.ClienteSnapshot;

import java.util.Optional;

public interface ClienteSnapshotRepositoryPort {

    ClienteSnapshot guardar(ClienteSnapshot snapshot);

    Optional<ClienteSnapshot> buscarPorClienteId(String clienteId);
}
