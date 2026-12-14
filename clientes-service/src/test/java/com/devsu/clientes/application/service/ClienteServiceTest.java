package com.devsu.clientes.application.service;

import com.devsu.clientes.domain.exception.ClienteDuplicadoException;
import com.devsu.clientes.domain.exception.ClienteNoEncontradoException;
import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.model.ClienteEvento;
import com.devsu.clientes.domain.model.DatosPersonales;
import com.devsu.clientes.domain.model.Genero;
import com.devsu.clientes.domain.port.in.ActualizarClienteParcialCommand;
import com.devsu.clientes.domain.port.in.CrearClienteCommand;
import com.devsu.clientes.domain.port.out.ClienteEventPublisherPort;
import com.devsu.clientes.domain.port.out.ClienteRepositoryPort;
import com.devsu.clientes.domain.port.out.PasswordEncoderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepositoryPort repository;
    @Mock
    private PasswordEncoderPort passwordEncoder;
    @Mock
    private ClienteEventPublisherPort eventPublisher;
    @InjectMocks
    private ClienteService service;

    private final DatosPersonales datos = new DatosPersonales("Marianela Montalvo", Genero.FEMENINO, 30,
            "1723456789", "Amazonas y NNUU", "097548965");

    @Test
    void debeCrearClienteConContrasenaCifradaYPublicarEvento() {
        when(repository.existePorClienteId("mmontalvo")).thenReturn(false);
        when(repository.existePorIdentificacion("1723456789")).thenReturn(false);
        when(passwordEncoder.cifrar("5678")).thenReturn("$2a$hash");
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        Cliente creado = service.crear(new CrearClienteCommand("mmontalvo", datos, "5678", null));

        assertThat(creado.getContrasenaCifrada()).isEqualTo("$2a$hash");
        assertThat(creado.estaActivo()).isTrue();
        ArgumentCaptor<ClienteEvento> evento = ArgumentCaptor.forClass(ClienteEvento.class);
        verify(eventPublisher).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo(ClienteEvento.TipoEvento.CREADO);
        assertThat(evento.getValue().clienteId()).isEqualTo("mmontalvo");
    }

    @Test
    void noDebeCrearClienteConClienteIdDuplicado() {
        when(repository.existePorClienteId("mmontalvo")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(new CrearClienteCommand("mmontalvo", datos, "5678", true)))
                .isInstanceOf(ClienteDuplicadoException.class);
        verify(repository, never()).guardar(any());
        verify(eventPublisher, never()).publicar(any());
    }

    @Test
    void debeActualizarParcialmenteSoloLosCamposEnviados() {
        Cliente existente = Cliente.reconstruir(1L, "mmontalvo", datos, "$2a$hash", true);
        when(repository.buscarPorClienteId("mmontalvo")).thenReturn(Optional.of(existente));
        when(repository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        Cliente actualizado = service.actualizarParcialmente("mmontalvo",
                new ActualizarClienteParcialCommand(null, null, null, null, "Nueva direccion", null, null, false));

        assertThat(actualizado.getDireccion()).isEqualTo("Nueva direccion");
        assertThat(actualizado.getNombre()).isEqualTo("Marianela Montalvo");
        assertThat(actualizado.estaActivo()).isFalse();
        verify(passwordEncoder, never()).cifrar(any());
    }

    @Test
    void debeFallarAlEliminarClienteInexistente() {
        when(repository.buscarPorClienteId("nadie")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar("nadie")).isInstanceOf(ClienteNoEncontradoException.class);
    }
}
