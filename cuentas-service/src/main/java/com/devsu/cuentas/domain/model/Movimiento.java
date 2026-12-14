package com.devsu.cuentas.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaccion sobre una cuenta. {@code valor} lleva signo y {@code saldo} es el saldo de la
 * cuenta inmediatamente despues de aplicar el movimiento.
 */
public class Movimiento {

    private final Long id;
    private final String numeroCuenta;
    private final LocalDateTime fecha;
    private TipoMovimiento tipoMovimiento;
    private BigDecimal valor;
    private BigDecimal saldo;

    private Movimiento(Long id, String numeroCuenta, LocalDateTime fecha, TipoMovimiento tipoMovimiento,
                       BigDecimal valor, BigDecimal saldo) {
        this.id = id;
        this.numeroCuenta = numeroCuenta;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldo = saldo;
    }

    static Movimiento registrar(String numeroCuenta, LocalDateTime fecha, BigDecimal valor, BigDecimal saldoResultante) {
        return new Movimiento(null, numeroCuenta, fecha, TipoMovimiento.desdeValor(valor), valor, saldoResultante);
    }

    public static Movimiento reconstruir(Long id, String numeroCuenta, LocalDateTime fecha,
                                         TipoMovimiento tipoMovimiento, BigDecimal valor, BigDecimal saldo) {
        return new Movimiento(id, numeroCuenta, fecha, tipoMovimiento, valor, saldo);
    }

    void corregir(BigDecimal nuevoValor, BigDecimal nuevoSaldo) {
        this.valor = nuevoValor;
        this.saldo = nuevoSaldo;
        this.tipoMovimiento = TipoMovimiento.desdeValor(nuevoValor);
    }

    public Long getId() {
        return id;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}
