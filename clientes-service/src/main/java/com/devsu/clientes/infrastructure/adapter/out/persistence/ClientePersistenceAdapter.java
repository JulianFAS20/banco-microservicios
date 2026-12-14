package com.devsu.clientes.infrastructure.adapter.out.persistence;

import com.devsu.clientes.domain.exception.ClienteNoEncontradoException;
import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.port.out.ClienteRepositoryPort;
import com.devsu.clientes.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Adaptador que implementa el puerto de repositorio usando Spring Data JPA. */
@Component
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final ClienteJpaRepository jpaRepository;

    public ClientePersistenceAdapter(ClienteJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteEntity entity = cliente.getId() == null
                ? new ClienteEntity()
                : jpaRepository.findById(cliente.getId())
                        .orElseThrow(() -> new ClienteNoEncontradoException(cliente.getClienteId()));
        ClientePersistenceMapper.copiarAEntidad(cliente, entity);
        return ClientePersistenceMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Cliente> buscarPorClienteId(String clienteId) {
        return jpaRepository.findByClienteId(clienteId).map(ClientePersistenceMapper::toDomain);
    }

    @Override
    public List<Cliente> listar() {
        return jpaRepository.findAll().stream().map(ClientePersistenceMapper::toDomain).toList();
    }

    @Override
    public boolean existePorClienteId(String clienteId) {
        return jpaRepository.existsByClienteId(clienteId);
    }

    @Override
    public boolean existePorIdentificacion(String identificacion) {
        return jpaRepository.existsByIdentificacion(identificacion);
    }

    @Override
    public void eliminar(Cliente cliente) {
        jpaRepository.deleteById(cliente.getId());
    }
}
