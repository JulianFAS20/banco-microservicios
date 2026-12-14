package com.devsu.cuentas.infrastructure;

import com.devsu.cuentas.IntegrationTest;
import com.devsu.cuentas.infrastructure.adapter.in.messaging.ClienteEventMessage;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.ClienteSnapshotJpaRepository;
import com.devsu.cuentas.infrastructure.adapter.out.persistence.CuentaJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * F6: prueba de integracion del flujo completo del microservicio de cuentas con PostgreSQL y
 * RabbitMQ reales: evento de cliente (asincrono) -> creacion de cuenta -> movimientos -> reporte.
 */
@IntegrationTest
class CuentasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private ClienteSnapshotJpaRepository snapshotRepository;
    @Autowired
    private CuentaJpaRepository cuentaRepository;

    @Test
    void flujoCompletoDeClienteCuentaMovimientosYReporte() throws Exception {
        // 1. El microservicio de clientes publica el alta de un cliente (comunicacion asincrona)
        rabbitTemplate.convertAndSend("clientes.exchange", "cliente.creado",
                new ClienteEventMessage("CREADO", "it-mmontalvo", "Marianela Montalvo", true, Instant.now()));
        await().atMost(Duration.ofSeconds(10)).until(() -> snapshotRepository.existsById("it-mmontalvo"));

        // 2. Creacion de cuentas
        crearCuenta("9225487", "CORRIENTE", 100);
        crearCuenta("9496825", "AHORROS", 540);

        // 3. Movimientos (F2) y saldo no disponible (F3)
        registrarMovimiento("9225487", 600).andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("DEPOSITO"))
                .andExpect(jsonPath("$.saldo").value(700));
        registrarMovimiento("9496825", -540).andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldo").value(0));
        registrarMovimiento("9496825", -1).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

        assertThat(cuentaRepository.findByNumeroCuenta("9225487").orElseThrow().getSaldoDisponible())
                .isEqualByComparingTo("700");

        // 4. Reporte de estado de cuenta (F4)
        String hoy = LocalDate.now().toString();
        mockMvc.perform(get("/api/reportes").param("fecha", hoy + "," + hoy).param("cliente", "it-mmontalvo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.cuentas.length()").value(2))
                .andExpect(jsonPath("$.cuentas[0].numeroCuenta").value("9225487"))
                .andExpect(jsonPath("$.cuentas[0].saldoDisponible").value(700))
                .andExpect(jsonPath("$.cuentas[0].movimientos[0].movimiento").value(600))
                .andExpect(jsonPath("$.cuentas[0].movimientos[0].saldoDisponible").value(700))
                .andExpect(jsonPath("$.cuentas[1].movimientos[0].movimiento").value(-540));

        // 5. La baja del cliente inactiva sus cuentas
        rabbitTemplate.convertAndSend("clientes.exchange", "cliente.eliminado",
                new ClienteEventMessage("ELIMINADO", "it-mmontalvo", "Marianela Montalvo", false, Instant.now()));
        await().atMost(Duration.ofSeconds(10))
                .until(() -> !cuentaRepository.findByNumeroCuenta("9225487").orElseThrow().getEstado());
    }

    @Test
    void noPermiteCrearCuentaParaClienteDesconocido() throws Exception {
        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"numeroCuenta":"9999999","tipoCuenta":"AHORROS","saldoInicial":10,"clienteId":"fantasma"}
                        """))
                .andExpect(status().isNotFound());
    }

    private void crearCuenta(String numero, String tipo, int saldoInicial) throws Exception {
        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"numeroCuenta":"%s","tipoCuenta":"%s","saldoInicial":%d,"estado":true,"clienteId":"it-mmontalvo"}
                        """.formatted(numero, tipo, saldoInicial)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoDisponible").value(saldoInicial));
    }

    private org.springframework.test.web.servlet.ResultActions registrarMovimiento(String numero, int valor)
            throws Exception {
        return mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numeroCuenta\":\"%s\",\"valor\":%d}".formatted(numero, valor)));
    }
}
