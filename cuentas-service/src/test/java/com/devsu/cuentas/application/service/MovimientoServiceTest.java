package com.devsu.cuentas.application.service;

import com.devsu.cuentas.domain.exception.CuentaNoEncontradaException;
import com.devsu.cuentas.domain.exception.SaldoNoDisponibleException;
import com.devsu.cuentas.domain.model.Cuenta;
import com.devsu.cuentas.domain.model.Movimiento;
import com.devsu.cuentas.domain.model.TipoCuenta;
import com.devsu.cuentas.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuentas.domain.port.out.MovimientoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private CuentaRepositoryPort cuentaRepository;
    @Mock
    private MovimientoRepositoryPort movimientoRepository;

    private MovimientoService service;
    private final Clock clock = Clock.fixed(Instant.parse("2022-02-10T15:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new MovimientoService(cuentaRepository, movimientoRepository, clock);
    }

    @Test
    void debeRegistrarMovimientoActualizandoSaldoYFecha() {
        Cuenta cuenta = Cuenta.reconstruir(1L, "225487", TipoCuenta.CORRIENTE, new BigDecimal("100"),
                new BigDecimal("100"), true, "mmontalvo");
        when(cuentaRepository.buscarPorNumeroParaActualizar("225487")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        Movimiento movimiento = service.registrar("225487", new BigDecimal("600"));

        assertThat(movimiento.getSaldo()).isEqualByComparingTo("700");
        assertThat(movimiento.getFecha()).isEqualTo(LocalDateTime.of(2022, 2, 10, 15, 0));
        verify(cuentaRepository).guardar(cuenta);
    }

    @Test
    void noDebePersistirNadaSiNoHaySaldo() {
        Cuenta cuenta = Cuenta.reconstruir(3L, "495878", TipoCuenta.AHORROS, BigDecimal.ZERO,
                BigDecimal.ZERO, true, "josorio");
        when(cuentaRepository.buscarPorNumeroParaActualizar("495878")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> service.registrar("495878", new BigDecimal("-10")))
                .isInstanceOf(SaldoNoDisponibleException.class);
        verify(cuentaRepository, never()).guardar(any());
        verify(movimientoRepository, never()).guardar(any());
    }

    @Test
    void debeFallarSiLaCuentaNoExiste() {
        when(cuentaRepository.buscarPorNumeroParaActualizar("000000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar("000000", BigDecimal.TEN))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }
}
