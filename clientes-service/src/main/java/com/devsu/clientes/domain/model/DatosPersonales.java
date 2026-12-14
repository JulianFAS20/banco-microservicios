package com.devsu.clientes.domain.model;

import com.devsu.clientes.domain.exception.DomainValidationException;

/**
 * Value object con los datos de una persona. Garantiza sus invariantes al construirse.
 */
public record DatosPersonales(
        String nombre,
        Genero genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono) {

    private static final int EDAD_MAXIMA = 150;

    public DatosPersonales {
        requerirTexto(nombre, "nombre");
        requerirTexto(identificacion, "identificacion");
        requerirTexto(direccion, "direccion");
        requerirTexto(telefono, "telefono");
        if (genero == null) {
            throw new DomainValidationException("El genero es obligatorio");
        }
        if (edad == null || edad < 0 || edad > EDAD_MAXIMA) {
            throw new DomainValidationException("La edad debe estar entre 0 y " + EDAD_MAXIMA);
        }
        nombre = nombre.trim();
        identificacion = identificacion.trim();
        direccion = direccion.trim();
        telefono = telefono.trim();
    }

    private static void requerirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DomainValidationException("El campo '" + campo + "' es obligatorio");
        }
    }
}
