package com.devsu.cuentas.application.service;

import com.devsu.cuentas.domain.exception.ClienteInactivoException;
import com.devsu.cuentas.domain.exception.ClienteNoEncontradoException;
import com.devsu.cuentas.domain.exception.CuentaDuplicadaException;
import com.devsu.cuentas.domain.exception.CuentaNoEncontradaException;
import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.TipoCuenta;
import com.devsu.cuentas.domain.port.in.CrearCuentaCommand;
import com.devsu.cuentas.domain.port.in.CuentaUseCase;
import com.devsu.cuentas.domain.port.out.ClienteSnapshotRepositoryPort;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.Objects.requireNonNullElse;

@Service
@Transactional
public class CuentaService implements CuentaUseCase {

    private final CuentaRepositoryPort cuentaRepository;
    private final ClienteSnapshotRepositoryPort clienteRepository;

    public CuentaService(CuentaRepositoryPort cuentaRepository, ClienteSnapshotRepositoryPort clienteRepository) {
        this.cuentaRepository = cuentaRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cuenta crear(CrearCuentaCommand command) {
        ClienteSnapshot cliente = clienteRepository.buscarPorClienteId(command.clienteId())
                .orElseThrow(() -> new ClienteNoEncontradoException(command.clienteId()));
        if (!cliente.estaActivo()) {
            throw new ClienteInactivoException(command.clienteId());
        }
        if (cuentaRepository.existePorNumero(command.numeroCuenta())) {
            throw new CuentaDuplicadaException(command.numeroCuenta());
        }
        Cuenta cuenta = Cuenta.abrir(command.numeroCuenta(), command.tipoCuenta(), command.saldoInicial(),
                requireNonNullElse(command.estado(), Boolean.TRUE), command.clienteId());
        return cuentaRepository.guardar(cuenta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> listar(String clienteId) {
        return clienteId == null || clienteId.isBlank()
                ? cuentaRepository.listar()
                : cuentaRepository.listarPorCliente(clienteId);
    }

    @Override
    @Transactional(readOnly = true)
    public Cuenta obtener(String numeroCuenta) {
        return buscarExistente(numeroCuenta);
    }

    @Override
    public Cuenta actualizar(String numeroCuenta, TipoCuenta tipoCuenta, boolean estado) {
        Cuenta cuenta = buscarExistente(numeroCuenta);
        cuenta.actualizar(tipoCuenta, estado);
        return cuentaRepository.guardar(cuenta);
    }

    @Override
    public Cuenta actualizarParcialmente(String numeroCuenta, TipoCuenta tipoCuenta, Boolean estado) {
        Cuenta cuenta = buscarExistente(numeroCuenta);
        cuenta.actualizar(requireNonNullElse(tipoCuenta, cuenta.getTipoCuenta()),
                requireNonNullElse(estado, cuenta.getEstado()));
        return cuentaRepository.guardar(cuenta);
    }

    private Cuenta buscarExistente(String numeroCuenta) {
        return cuentaRepository.buscarPorNumero(numeroCuenta)
                .orElseThrow(() -> new CuentaNoEncontradaException(numeroCuenta));
    }
}
