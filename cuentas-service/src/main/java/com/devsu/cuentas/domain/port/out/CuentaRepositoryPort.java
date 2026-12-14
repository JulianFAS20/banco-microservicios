package com.devsu.cuentas.domain.port.out;

import com.devsu.cuentas.domain.model.Cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaRepositoryPort {

    Cuenta guardar(Cuenta cuenta);

    Optional<Cuenta> buscarPorNumero(String numeroCuenta);

    /** Obtiene la cuenta bloqueando su fila hasta el fin de la transaccion (evita carreras sobre el saldo). */
    Optional<Cuenta> buscarPorNumeroParaActualizar(String numeroCuenta);

    List<Cuenta> listar();

    List<Cuenta> listarPorCliente(String clienteId);

    boolean existePorNumero(String numeroCuenta);
}
