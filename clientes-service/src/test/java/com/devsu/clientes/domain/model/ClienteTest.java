package com.devsu.clientes.domain.model;

import com.devsu.clientes.domain.exception.DomainValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** F5: pruebas unitarias de la entidad de dominio Cliente. */
class ClienteTest {

    private static DatosPersonales datosJoseLema() {
        return new DatosPersonales("Jose Lema", Genero.MASCULINO, 35, "1712345678",
                "Otavalo sn y principal", "098254785");
    }

    @Test
    @DisplayName("Crea un cliente nuevo con sus datos de persona y estado")
    void debeCrearClienteConDatosDePersona() {
        Cliente cliente = Cliente.crear("jlema", datosJoseLema(), "hash-1234", true);

        assertThat(cliente).isInstanceOf(Persona.class);
        assertThat(cliente.getId()).isNull();
        assertThat(cliente.getClienteId()).isEqualTo("jlema");
        assertThat(cliente.getNombre()).isEqualTo("Jose Lema");
        assertThat(cliente.getDireccion()).isEqualTo("Otavalo sn y principal");
        assertThat(cliente.getTelefono()).isEqualTo("098254785");
        assertThat(cliente.getContrasenaCifrada()).isEqualTo("hash-1234");
        assertThat(cliente.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("Puede desactivarse y activarse nuevamente")
    void debeCambiarDeEstado() {
        Cliente cliente = Cliente.crear("jlema", datosJoseLema(), "hash-1234", true);

        cliente.desactivar();
        assertThat(cliente.estaActivo()).isFalse();

        cliente.activar();
        assertThat(cliente.estaActivo()).isTrue();
    }

    @Test
    @DisplayName("Actualiza sus datos personales conservando su identificador de cliente")
    void debeActualizarDatosPersonales() {
        Cliente cliente = Cliente.crear("jlema", datosJoseLema(), "hash-1234", true);
        DatosPersonales nuevos = new DatosPersonales("Jose Lema", Genero.MASCULINO, 36, "1712345678",
                "Av. Amazonas y Colon", "0999999999");

        cliente.actualizarDatos(nuevos);

        assertThat(cliente.getClienteId()).isEqualTo("jlema");
        assertThat(cliente.getEdad()).isEqualTo(36);
        assertThat(cliente.getDireccion()).isEqualTo("Av. Amazonas y Colon");
    }

    @Test
    @DisplayName("Rechaza un cliente sin clienteId")
    void debeRechazarClienteSinClienteId() {
        assertThatThrownBy(() -> Cliente.crear(" ", datosJoseLema(), "hash-1234", true))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("clienteId");
    }

    @Test
    @DisplayName("Rechaza un cliente sin contrasena")
    void debeRechazarClienteSinContrasena() {
        assertThatThrownBy(() -> Cliente.crear("jlema", datosJoseLema(), null, true))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("contrasena");
    }

    @Test
    @DisplayName("Rechaza datos personales con nombre vacio o edad invalida")
    void debeRechazarDatosPersonalesInvalidos() {
        assertThatThrownBy(() -> new DatosPersonales("", Genero.FEMENINO, 30, "1", "dir", "099"))
                .isInstanceOf(DomainValidationException.class);
        assertThatThrownBy(() -> new DatosPersonales("Ana", Genero.FEMENINO, -1, "1", "dir", "099"))
                .isInstanceOf(DomainValidationException.class);
    }
}
