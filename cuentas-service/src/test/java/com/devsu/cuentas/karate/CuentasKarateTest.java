package com.devsu.cuentas.karate;

import com.devsu.cuentas.IntegrationTest;
import com.devsu.cuentas.domain.model.ClienteSnapshot;
import com.devsu.cuentas.domain.port.out.ClienteSnapshotRepositoryPort;
import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Ejecuta las pruebas Karate contra la aplicacion levantada en un puerto aleatorio (corre con mvn test). */
@IntegrationTest
class CuentasKarateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ClienteSnapshotRepositoryPort clienteRepository;

    @Test
    void ejecutarFeaturesDeCuentasMovimientosYReportes() {
        // Precondicion: el cliente ya fue replicado desde el microservicio de clientes
        clienteRepository.guardar(new ClienteSnapshot("karate-jlema", "Jose Lema", true, Instant.now()));

        Results results = Runner.path("classpath:karate")
                .systemProperty("baseUrl", "http://localhost:" + port + "/api")
                .outputCucumberJson(false)
                .parallel(1);
        assertThat(results.getFailCount()).as(results.getErrorMessages()).isZero();
    }
}
