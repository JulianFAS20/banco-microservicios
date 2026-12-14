package com.devsu.clientes.application.service;

import com.devsu.clientes.domain.exception.ClienteDuplicadoException;
import com.devsu.clientes.domain.exception.ClienteNoEncontradoException;
import com.devsu.clientes.domain.model.Cliente;
import com.devsu.clientes.domain.model.ClienteEvento;
import com.devsu.clientes.domain.model.ClienteEvento.TipoEvento;
import com.devsu.clientes.domain.model.DatosPersonales;
import com.devsu.clientes.domain.port.in.ActualizarClienteCommand;
import com.devsu.clientes.domain.port.in.ActualizarClienteParcialCommand;
import com.devsu.clientes.domain.port.in.ClienteUseCase;
import com.devsu.clientes.domain.port.in.CrearClienteCommand;
import com.devsu.clientes.domain.port.out.ClienteEventPublisherPort;
import com.devsu.clientes.domain.port.out.ClienteRepositoryPort;
import com.devsu.clientes.domain.port.out.PasswordEncoderPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.Objects.requireNonNullElse;

@Service
@Transactional
public class ClienteService implements ClienteUseCase {

    private final ClienteRepositoryPort clienteRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final ClienteEventPublisherPort eventPublisher;

    public ClienteService(ClienteRepositoryPort clienteRepository,
                          PasswordEncoderPort passwordEncoder,
                          ClienteEventPublisherPort eventPublisher) {
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Cliente crear(CrearClienteCommand command) {
        if (clienteRepository.existePorClienteId(command.clienteId())) {
            throw new ClienteDuplicadoException("Ya existe un cliente con clienteId '" + command.clienteId() + "'");
        }
        validarIdentificacionDisponible(command.datosPersonales().identificacion());

        Cliente cliente = Cliente.crear(
                command.clienteId(),
                command.datosPersonales(),
                passwordEncoder.cifrar(command.contrasena()),
                requireNonNullElse(command.estado(), Boolean.TRUE));

        Cliente guardado = clienteRepository.guardar(cliente);
        eventPublisher.publicar(ClienteEvento.de(TipoEvento.CREADO, guardado));
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clienteRepository.listar();
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente obtener(String clienteId) {
        return buscarExistente(clienteId);
    }

    @Override
    public Cliente actualizar(String clienteId, ActualizarClienteCommand command) {
        Cliente cliente = buscarExistente(clienteId);
        if (!cliente.getIdentificacion().equals(command.datosPersonales().identificacion())) {
            validarIdentificacionDisponible(command.datosPersonales().identificacion());
        }
        cliente.actualizarDatos(command.datosPersonales());
        cliente.cambiarEstado(command.estado());
        if (command.contrasena() != null && !command.contrasena().isBlank()) {
            cliente.cambiarContrasena(passwordEncoder.cifrar(command.contrasena()));
        }
        return guardarYNotificar(cliente);
    }

    @Override
    public Cliente actualizarParcialmente(String clienteId, ActualizarClienteParcialCommand command) {
        Cliente cliente = buscarExistente(clienteId);
        DatosPersonales actuales = cliente.getDatosPersonales();

        String identificacion = requireNonNullElse(command.identificacion(), actuales.identificacion());
        if (!actuales.identificacion().equals(identificacion)) {
            validarIdentificacionDisponible(identificacion);
        }
        cliente.actualizarDatos(new DatosPersonales(
                requireNonNullElse(command.nombre(), actuales.nombre()),
                requireNonNullElse(command.genero(), actuales.genero()),
                requireNonNullElse(command.edad(), actuales.edad()),
                identificacion,
                requireNonNullElse(command.direccion(), actuales.direccion()),
                requireNonNullElse(command.telefono(), actuales.telefono())));

        if (command.estado() != null) {
            cliente.cambiarEstado(command.estado());
        }
        if (command.contrasena() != null && !command.contrasena().isBlank()) {
            cliente.cambiarContrasena(passwordEncoder.cifrar(command.contrasena()));
        }
        return guardarYNotificar(cliente);
    }

    @Override
    public void eliminar(String clienteId) {
        Cliente cliente = buscarExistente(clienteId);
        clienteRepository.eliminar(cliente);
        eventPublisher.publicar(ClienteEvento.de(TipoEvento.ELIMINADO, cliente));
    }

    private Cliente guardarYNotificar(Cliente cliente) {
        Cliente guardado = clienteRepository.guardar(cliente);
        eventPublisher.publicar(ClienteEvento.de(TipoEvento.ACTUALIZADO, guardado));
        return guardado;
    }

    private Cliente buscarExistente(String clienteId) {
        return clienteRepository.buscarPorClienteId(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
    }

    private void validarIdentificacionDisponible(String identificacion) {
        if (clienteRepository.existePorIdentificacion(identificacion)) {
            throw new ClienteDuplicadoException("Ya existe un cliente con identificacion '" + identificacion + "'");
        }
    }
}
