package com.devsu.clientes.domain.model;

import com.devsu.clientes.domain.exception.DomainValidationException;

import java.util.Objects;

/**
 * Cliente del banco. Hereda los datos de {@link Persona} y agrega sus credenciales y estado.
 * La contrasena siempre llega ya cifrada: el dominio nunca maneja contrasenas en texto plano.
 */
public class Cliente extends Persona {

    private final String clienteId;
    private String contrasenaCifrada;
    private boolean estado;

    private Cliente(Long id, String clienteId, DatosPersonales datosPersonales,
                    String contrasenaCifrada, boolean estado) {
        super(id, Objects.requireNonNull(datosPersonales, "datosPersonales"));
        if (clienteId == null || clienteId.isBlank()) {
            throw new DomainValidationException("El clienteId es obligatorio");
        }
        validarContrasena(contrasenaCifrada);
        this.clienteId = clienteId.trim();
        this.contrasenaCifrada = contrasenaCifrada;
        this.estado = estado;
    }

    /** Crea un cliente nuevo (aun no persistido). */
    public static Cliente crear(String clienteId, DatosPersonales datosPersonales,
                                String contrasenaCifrada, boolean estado) {
        return new Cliente(null, clienteId, datosPersonales, contrasenaCifrada, estado);
    }

    /** Reconstruye un cliente existente a partir de su estado persistido. */
    public static Cliente reconstruir(Long id, String clienteId, DatosPersonales datosPersonales,
                                      String contrasenaCifrada, boolean estado) {
        return new Cliente(id, clienteId, datosPersonales, contrasenaCifrada, estado);
    }

    public void actualizarDatos(DatosPersonales nuevosDatos) {
        cambiarDatosPersonales(Objects.requireNonNull(nuevosDatos, "nuevosDatos"));
    }

    public void cambiarContrasena(String nuevaContrasenaCifrada) {
        validarContrasena(nuevaContrasenaCifrada);
        this.contrasenaCifrada = nuevaContrasenaCifrada;
    }

    public void activar() {
        this.estado = true;
    }

    public void desactivar() {
        this.estado = false;
    }

    public void cambiarEstado(boolean nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public boolean estaActivo() {
        return estado;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getContrasenaCifrada() {
        return contrasenaCifrada;
    }

    public boolean getEstado() {
        return estado;
    }

    private static void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            throw new DomainValidationException("La contrasena es obligatoria");
        }
    }
}
