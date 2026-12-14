package com.devsu.cuentas.domain.model;

import com.devsu.cuentas.domain.exception.CuentaInactivaException;
import com.devsu.cuentas.domain.exception.DomainValidationException;
import com.devsu.cuentas.domain.exception.MovimientoNoModificableException;
import com.devsu.cuentas.domain.exception.SaldoNoDisponibleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Agregado Cuenta. Concentra la regla central del negocio: un movimiento actualiza el saldo
 * disponible y nunca puede dejarlo negativo.
 */
public class Cuenta {

    private static final int ESCALA = 2;

    private final Long id;
    private final String numeroCuenta;
    private TipoCuenta tipoCuenta;
    private final BigDecimal saldoInicial;
    private BigDecimal saldoDisponible;
    private boolean estado;
    private final String clienteId;

    private Cuenta(Long id, String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                   BigDecimal saldoDisponible, boolean estado, String clienteId) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new DomainValidationException("El numero de cuenta es obligatorio");
        }
        if (clienteId == null || clienteId.isBlank()) {
            throw new DomainValidationException("El cliente de la cuenta es obligatorio");
        }
        this.id = id;
        this.numeroCuenta = numeroCuenta.trim();
        this.tipoCuenta = Objects.requireNonNull(tipoCuenta, "tipoCuenta");
        this.saldoInicial = escalar(saldoInicial);
        this.saldoDisponible = escalar(saldoDisponible);
        this.estado = estado;
        this.clienteId = clienteId;
    }

    /** Apertura de una cuenta nueva: el saldo disponible arranca igual al saldo inicial. */
    public static Cuenta abrir(String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                               boolean estado, String clienteId) {
        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new DomainValidationException("El saldo inicial no puede ser negativo");
        }
        return new Cuenta(null, numeroCuenta, tipoCuenta, saldoInicial, saldoInicial, estado, clienteId);
    }

    public static Cuenta reconstruir(Long id, String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                                     BigDecimal saldoDisponible, boolean estado, String clienteId) {
        return new Cuenta(id, numeroCuenta, tipoCuenta, saldoInicial, saldoDisponible, estado, clienteId);
    }

    /**
     * Registra un movimiento. Valor positivo = deposito, negativo = retiro.
     *
     * @throws SaldoNoDisponibleException si el saldo resultante quedaria negativo
     */
    public Movimiento registrarMovimiento(BigDecimal valor, LocalDateTime fecha) {
        validarActiva();
        BigDecimal valorEscalado = validarValor(valor);
        BigDecimal nuevoSaldo = calcularSaldo(saldoDisponible, valorEscalado);
        this.saldoDisponible = nuevoSaldo;
        return Movimiento.registrar(numeroCuenta, fecha, valorEscalado, nuevoSaldo);
    }

    /**
     * Corrige el valor del ultimo movimiento de la cuenta: revierte su efecto y aplica el nuevo valor.
     * Solo se permite sobre el ultimo movimiento para no romper los saldos historicos.
     */
    public void corregirUltimoMovimiento(Movimiento ultimoMovimiento, BigDecimal nuevoValor) {
        validarActiva();
        if (!numeroCuenta.equals(ultimoMovimiento.getNumeroCuenta())
                || ultimoMovimiento.getSaldo().compareTo(saldoDisponible) != 0) {
            throw new MovimientoNoModificableException(
                    "Solo se puede modificar el ultimo movimiento registrado de la cuenta");
        }
        BigDecimal valorEscalado = validarValor(nuevoValor);
        BigDecimal saldoPrevio = saldoDisponible.subtract(ultimoMovimiento.getValor());
        BigDecimal nuevoSaldo = calcularSaldo(saldoPrevio, valorEscalado);
        this.saldoDisponible = nuevoSaldo;
        ultimoMovimiento.corregir(valorEscalado, nuevoSaldo);
    }

    public void actualizar(TipoCuenta nuevoTipo, boolean nuevoEstado) {
        this.tipoCuenta = Objects.requireNonNull(nuevoTipo, "tipoCuenta");
        this.estado = nuevoEstado;
    }

    public void desactivar() {
        this.estado = false;
    }

    public boolean estaActiva() {
        return estado;
    }

    private void validarActiva() {
        if (!estado) {
            throw new CuentaInactivaException(numeroCuenta);
        }
    }

    private static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() == 0) {
            throw new DomainValidationException("El valor del movimiento debe ser distinto de cero");
        }
        return escalar(valor);
    }

    private static BigDecimal calcularSaldo(BigDecimal saldoBase, BigDecimal valor) {
        BigDecimal resultado = saldoBase.add(valor);
        if (resultado.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        return resultado;
    }

    private static BigDecimal escalar(BigDecimal valor) {
        return Objects.requireNonNull(valor, "valor").setScale(ESCALA, RoundingMode.HALF_EVEN);
    }

    public Long getId() {
        return id;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public BigDecimal getSaldoDisponible() {
        return saldoDisponible;
    }

    public boolean getEstado() {
        return estado;
    }

    public String getClienteId() {
        return clienteId;
    }
}
