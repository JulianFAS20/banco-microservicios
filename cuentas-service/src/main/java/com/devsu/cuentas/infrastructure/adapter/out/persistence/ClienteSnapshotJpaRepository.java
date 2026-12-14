package com.devsu.cuentas.infrastructure.adapter.out.persistence;

import com.devsu.cuentas.infrastructure.adapter.out.persistence.entity.ClienteSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteSnapshotJpaRepository extends JpaRepository<ClienteSnapshotEntity, String> {
}
