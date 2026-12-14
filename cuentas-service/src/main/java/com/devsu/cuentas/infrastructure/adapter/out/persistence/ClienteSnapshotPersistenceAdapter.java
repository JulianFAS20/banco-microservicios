package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.port.out.ClienteSnapshotRepositoryPort;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.ClienteSnapshotEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ClienteSnapshotPersistenceAdapter implements ClienteSnapshotRepositoryPort {

    private final ClienteSnapshotJpaRepository jpaRepository;

    public ClienteSnapshotPersistenceAdapter(ClienteSnapshotJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ClienteSnapshot guardar(ClienteSnapshot snapshot) {
        ClienteSnapshotEntity entity = jpaRepository.findById(snapshot.getClienteId())
                .orElseGet(ClienteSnapshotEntity::new);
        PersistenceMapper.copiar(snapshot, entity);
        return PersistenceMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ClienteSnapshot> buscarPorClienteId(String clienteId) {
        return jpaRepository.findById(clienteId).map(PersistenceMapper::toDomain);
    }
}
