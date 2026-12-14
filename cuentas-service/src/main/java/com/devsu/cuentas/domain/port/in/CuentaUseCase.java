package com.devsu.cuentas.domain.port.in;

import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.TipoCuenta;

import java.util.List;

public interface CuentaUseCase {

    Cuenta crear(CrearCuentaCommand command);

    List<Cuenta> listar(String clienteId);

    Cuenta obtener(String numeroCuenta);

    /** PUT: reemplaza los datos modificables (tipo y estado). */
    Cuenta actualizar(String numeroCuenta, TipoCuenta tipoCuenta, boolean estado);

    /** PATCH: solo aplica los campos no nulos. */
    Cuenta actualizarParcialmente(String numeroCuenta, TipoCuenta tipoCuenta, Boolean estado);
}
