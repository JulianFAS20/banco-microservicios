package com.devsu.clientes.infrastructure;

import com.devsu.clientes.IntegrationTest;
import com.devsu.clientes.infrastructure.adapter.out.persistence.ClienteJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * F6: prueba de integracion de punta a punta del microservicio de clientes
 * (HTTP -> casos de uso -> PostgreSQL -> RabbitMQ) con contenedores reales.
 */
@IntegrationTest
class ClienteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ClienteJpaRepository jpaRepository;
    @Autowired
    private AmqpAdmin amqpAdmin;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private TopicExchange clientesExchange;

    private Queue colaDePrueba;

    @BeforeEach
    void escucharEventos() {
        colaDePrueba = new AnonymousQueue();
        amqpAdmin.declareQueue(colaDePrueba);
        amqpAdmin.declareBinding(BindingBuilder.bind(colaDePrueba).to(clientesExchange).with("cliente.*"));
    }

    @Test
    void debeCrearClientePersistirloConContrasenaCifradaYPublicarEvento() throws Exception {
        String body = """
                {"clienteId":"jlema","nombre":"Jose Lema","genero":"MASCULINO","edad":35,
                 "identificacion":"1712345678","direccion":"Otavalo sn y principal",
                 "telefono":"098254785","contrasena":"1234","estado":true}
                """;

        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/clientes/jlema")))
                .andExpect(jsonPath("$.clienteId").value("jlema"))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.contrasena").doesNotExist());

        mockMvc.perform(get("/api/clientes/jlema"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Otavalo sn y principal"));

        String hash = jpaRepository.findByClienteId("jlema").orElseThrow().getContrasena();
        assertThat(hash).isNotEqualTo("1234").startsWith("$2");

        Message evento = rabbitTemplate.receive(colaDePrueba.getName(), 5_000);
        assertThat(evento).isNotNull();
        assertThat(new String(evento.getBody(), StandardCharsets.UTF_8))
                .contains("\"tipo\":\"CREADO\"")
                .contains("\"clienteId\":\"jlema\"");

        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void debeResponder400ConDetalleDeCamposInvalidos() throws Exception {
        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores").isArray());
    }

    @Test
    void debeResponder404CuandoElClienteNoExiste() throws Exception {
        mockMvc.perform(get("/api/clientes/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("no-existe")));
    }
}
