package com.devsu.clientes.domain.port.out;

import com.devsu.clientes.domain.model.ClienteEvento;

public interface ClienteEventPublisherPort {

    void publicar(ClienteEvento evento);
}
