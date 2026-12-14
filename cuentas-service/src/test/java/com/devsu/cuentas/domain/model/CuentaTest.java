package com.devsu.cuentas.domain.model;

import com.devsu.cuentas.domain.exception.CuentaInactivaException;
import com.devsu.cuentas.domain.exception.DomainValidationException;
import com.devsu.cuentas.domain.exception.MovimientoNoModificableException;
import com.devsu.cuentas.domain.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuentaTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2022, 2, 10, 10, 0);

    private static Cuenta cuenta(String saldoInicial) {
        return Cuenta.abrir("478758", TipoCuenta.AHORROS, new BigDecimal(saldoInicial), true, "jlema");
    }

    @Test
    @DisplayName("Al abrir la cuenta el saldo disponible es igual al saldo inicial")
    void saldoDisponibleInicialIgualAlSaldoInicial() {
        Cuenta cuenta = cuenta("2000");

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2000");
        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo("2000");
    }

    @Test
    @DisplayName("F2: un deposito (valor positivo) aumenta el saldo y queda registrado")
    void depositoAumentaSaldo() {
        Cuenta cuenta = Cuenta.abrir("225487", TipoCuenta.CORRIENTE, new BigDecimal("100"), true, "mmontalvo");

        Movimiento movimiento = cuenta.registrarMovimiento(new BigDecimal("600"), AHORA);

        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.DEPOSITO);
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("700");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("700");
        assertThat(cuenta.getSaldoInicial()).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("F2: un retiro (valor negativo) disminuye el saldo")
    void retiroDisminuyeSaldo() {
        Cuenta cuenta = cuenta("2000");

        Movimiento movimiento = cuenta.registrarMovimiento(new BigDecimal("-575"), AHORA);

        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.RETIRO);
        assertThat(movimiento.getValor()).isEqualByComparingTo("-575");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425");
    }

    @Test
    @DisplayName("Un retiro por el saldo exacto deja la cuenta en cero")
    void retiroPorSaldoExactoDejaCero() {
        Cuenta cuenta = Cuenta.abrir("496825", TipoCuenta.AHORROS, new BigDecimal("540"), true, "mmontalvo");

        cuenta.registrarMovimiento(new BigDecimal("-540"), AHORA);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("F3: un retiro mayor al saldo lanza 'Saldo no disponible' y no altera el saldo")
    void retiroSinSaldoLanzaSaldoNoDisponible() {
        Cuenta cuenta = Cuenta.abrir("495878", TipoCuenta.AHORROS, BigDecimal.ZERO, true, "josorio");

        assertThatThrownBy(() -> cuenta.registrarMovimiento(new BigDecimal("-1"), AHORA))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("0");
    }

    @Test
    void rechazaMovimientoDeValorCero() {
        assertThatThrownBy(() -> cuenta("100").registrarMovimiento(BigDecimal.ZERO, AHORA))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    void rechazaMovimientosEnCuentaInactiva() {
        Cuenta cuenta = cuenta("100");
        cuenta.desactivar();

        assertThatThrownBy(() -> cuenta.registrarMovimiento(BigDecimal.TEN, AHORA))
                .isInstanceOf(CuentaInactivaException.class);
    }

    @Test
    void rechazaSaldoInicialNegativo() {
        assertThatThrownBy(() -> cuenta("-1")).isInstanceOf(DomainValidationException.class);
    }

    @Test
    @DisplayName("Corregir el ultimo movimiento revierte su efecto y aplica el nuevo valor")
    void corrigeUltimoMovimiento() {
        Cuenta cuenta = cuenta("1000");
        Movimiento ultimo = cuenta.registrarMovimiento(new BigDecimal("-200"), AHORA);

        cuenta.corregirUltimoMovimiento(ultimo, new BigDecimal("-300"));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("700");
        assertThat(ultimo.getSaldo()).isEqualByComparingTo("700");
        assertThat(ultimo.getValor()).isEqualByComparingTo("-300");
    }

    @Test
    void noPermiteCorregirUnMovimientoQueNoEsElUltimo() {
        Cuenta cuenta = cuenta("1000");
        Movimiento primero = cuenta.registrarMovimiento(new BigDecimal("-200"), AHORA);
        cuenta.registrarMovimiento(new BigDecimal("-100"), AHORA);

        assertThatThrownBy(() -> cuenta.corregirUltimoMovimiento(primero, new BigDecimal("-50")))
                .isInstanceOf(MovimientoNoModificableException.class);
    }

    @Test
    void laCorreccionTambienRespetaElSaldoDisponible() {
        Cuenta cuenta = cuenta("100");
        Movimiento ultimo = cuenta.registrarMovimiento(new BigDecimal("-50"), AHORA);

        assertThatThrownBy(() -> cuenta.corregirUltimoMovimiento(ultimo, new BigDecimal("-150")))
                .isInstanceOf(SaldoNoDisponibleException.class);
    }
}
