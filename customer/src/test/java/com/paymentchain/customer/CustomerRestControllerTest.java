package com.paymentchain.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paymentchain.customer.controller.CustomerRestController;
import com.paymentchain.customer.entities.Customer;
import com.paymentchain.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.boot.autoconfigure.web.reactive.ReactiveWebServerFactoryAutoConfiguration;
import org.springframework.cloud.netflix.eureka.EurekaClientAutoConfiguration;
import org.springframework.cloud.netflix.eureka.EurekaDiscoveryClientConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias del CustomerRestController usando MockMvc.
 * Se mockean el repositorio y WebClient.Builder para aislar el controller.
 */
@WebMvcTest(CustomerRestController.class)
@ActiveProfiles("test")
@ImportAutoConfiguration(exclude = {
    ReactiveWebServerFactoryAutoConfiguration.class,
    EurekaClientAutoConfiguration.class,
    EurekaDiscoveryClientConfiguration.class
})
class CustomerRestControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    CustomerRepository customerRepository;

    // WebClient.Builder es un bean creado en CustomerApplication;
    // hay que mockearlo para que @WebMvcTest no falle al buscarlo.
    @MockBean
    WebClient.Builder webClientBuilder;

    private Customer customerAlpha;

    @BeforeEach
    void setUp() {
        customerAlpha = new Customer();
        customerAlpha.setId(1L);
        customerAlpha.setName("Juan");
        customerAlpha.setSurname("Pérez");
        customerAlpha.setPhone("+56912345678");
        customerAlpha.setIban("ES7620770024003102575766");
        customerAlpha.setProducts(new ArrayList<>());
    }

    // ── GET /customer ────────────────────────────────────────────────
    @Test
    @DisplayName("GET /customer retorna 200 y lista vacía")
    void list_sinClientes_retornaListaVacia() throws Exception {
        when(customerRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/customer"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /customer retorna 200 con lista de clientes")
    void list_conClientes_retornaLista() throws Exception {
        when(customerRepository.findAll()).thenReturn(List.of(customerAlpha));

        mockMvc.perform(get("/customer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Juan"))
                .andExpect(jsonPath("$[0].surname").value("Pérez"));
    }

    // ── GET /customer/{id} ───────────────────────────────────────────
    @Test
    @DisplayName("GET /customer/99 retorna 404 cuando no existe")
    void get_clienteNoExiste_retorna404() throws Exception {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/customer/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /customer/1 retorna 200 con cliente sin productos")
    void get_clienteSinProductos_retornaOk() throws Exception {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customerAlpha));

        mockMvc.perform(get("/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"))
                .andExpect(jsonPath("$.products").isArray())
                .andExpect(jsonPath("$.products").isEmpty());
    }

    // ── POST /customer ───────────────────────────────────────────────
    @Test
    @DisplayName("POST /customer retorna 201 con el cliente creado")
    void post_clienteValido_retorna201() throws Exception {
        when(customerRepository.save(any(Customer.class))).thenReturn(customerAlpha);

        mockMvc.perform(post("/customer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customerAlpha)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Juan"));
    }

    // ── PUT /customer/{id} ───────────────────────────────────────────
    @Test
    @DisplayName("PUT /customer/99 retorna 404 cuando no existe")
    void put_clienteNoExiste_retorna404() throws Exception {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/customer/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customerAlpha)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /customer/1 retorna 200 con datos actualizados")
    void put_clienteExistente_retornaActualizado() throws Exception {
        Customer actualizado = new Customer();
        actualizado.setId(1L);
        actualizado.setName("Juan Modificado");
        actualizado.setPhone("+56999999999");
        actualizado.setProducts(new ArrayList<>());

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customerAlpha));
        when(customerRepository.save(any(Customer.class))).thenReturn(actualizado);

        mockMvc.perform(put("/customer/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan Modificado"));
    }

    // ── DELETE /customer/{id} ────────────────────────────────────────
    @Test
    @DisplayName("DELETE /customer/1 retorna 204")
    void delete_clienteExistente_retorna204() throws Exception {
        when(customerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(customerRepository).deleteById(1L);

        mockMvc.perform(delete("/customer/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /customer/99 retorna 404")
    void delete_clienteNoExiste_retorna404() throws Exception {
        when(customerRepository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/customer/99"))
                .andExpect(status().isNotFound());
    }
}
