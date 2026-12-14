package com.devsu.clientes.domain.model;

/**
 * Persona del dominio. Clase base de {@link Cliente}.
 */
public abstract class Persona {

    private final Long id;
    private DatosPersonales datosPersonales;

    protected Persona(Long id, DatosPersonales datosPersonales) {
        this.id = id;
        this.datosPersonales = datosPersonales;
    }

    protected void cambiarDatosPersonales(DatosPersonales nuevosDatos) {
        this.datosPersonales = nuevosDatos;
    }

    public Long getId() {
        return id;
    }

    public DatosPersonales getDatosPersonales() {
        return datosPersonales;
    }

    public String getNombre() {
        return datosPersonales.nombre();
    }

    public Genero getGenero() {
        return datosPersonales.genero();
    }

    public Integer getEdad() {
        return datosPersonales.edad();
    }

    public String getIdentificacion() {
        return datosPersonales.identificacion();
    }

    public String getDireccion() {
        return datosPersonales.direccion();
    }

    public String getTelefono() {
        return datosPersonales.telefono();
    }
}
