package com.devsu.clientes.karate;

import com.devsu.clientes.IntegrationTest;
import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

/** Ejecuta las pruebas Karate contra la aplicacion levantada en un puerto aleatorio (corre con mvn test). */
@IntegrationTest
class ClientesKarateTest {

    @LocalServerPort
    private int port;

    @Test
    void ejecutarFeaturesDeClientes() {
        Results results = Runner.path("classpath:karate")
                .systemProperty("baseUrl", "http://localhost:" + port + "/api")
                .outputCucumberJson(false)
                .parallel(1);
        assertThat(results.getFailCount()).as(results.getErrorMessages()).isZero();
    }
}
