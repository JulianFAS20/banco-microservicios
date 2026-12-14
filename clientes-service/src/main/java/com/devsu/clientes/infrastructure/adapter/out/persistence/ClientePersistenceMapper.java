package com.devsu.clientes.infrastructure.adapter.out.persistence;

import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.model.DatosPersonales;
import com.devsu.clientes.infrastructure.adapter.out.persistence.entity.ClienteEntity;

final class ClientePersistenceMapper {

    private ClientePersistenceMapper() {
    }

    static Cliente toDomain(ClienteEntity entity) {
        DatosPersonales datos = new DatosPersonales(
                entity.getNombre(),
                entity.getGenero(),
                entity.getEdad(),
                entity.getIdentificacion(),
                entity.getDireccion(),
                entity.getTelefono());
        return Cliente.reconstruir(entity.getId(), entity.getClienteId(), datos,
                entity.getContrasena(), entity.getEstado());
    }

    static void copiarAEntidad(Cliente cliente, ClienteEntity entity) {
        entity.setClienteId(cliente.getClienteId());
        entity.setNombre(cliente.getNombre());
        entity.setGenero(cliente.getGenero());
        entity.setEdad(cliente.getEdad());
        entity.setIdentificacion(cliente.getIdentificacion());
        entity.setDireccion(cliente.getDireccion());
        entity.setTelefono(cliente.getTelefono());
        entity.setContrasena(cliente.getContrasenaCifrada());
        entity.setEstado(cliente.getEstado());
    }
}
