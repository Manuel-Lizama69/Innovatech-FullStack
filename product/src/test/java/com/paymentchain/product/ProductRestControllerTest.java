package com.paymentchain.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paymentchain.product.controller.ProductRestController;
import com.paymentchain.product.entities.Product;
import com.paymentchain.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.netflix.eureka.EurekaClientAutoConfiguration;
import org.springframework.cloud.netflix.eureka.EurekaDiscoveryClientConfiguration;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductRestController.class)
@ImportAutoConfiguration(exclude = {
    EurekaClientAutoConfiguration.class,
    EurekaDiscoveryClientConfiguration.class
})
class ProductRestControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  ProductRepository productRepository;

    private Product cuentaCorriente;

    @BeforeEach
    void setUp() {
        cuentaCorriente = new Product();
        cuentaCorriente.setId(1L);
        cuentaCorriente.setName("Cuenta Corriente");
        cuentaCorriente.setCode("CC-001");
        cuentaCorriente.setDescription("Cuenta estandar");
    }

    @Test @DisplayName("GET /product retorna lista")
    void list_retornaProductos() throws Exception {
        when(productRepository.findAll()).thenReturn(List.of(cuentaCorriente));
        mockMvc.perform(get("/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cuenta Corriente"))
                .andExpect(jsonPath("$[0].code").value("CC-001"));
    }

    @Test @DisplayName("GET /product/1 retorna 200")
    void get_existente_retornaOk() throws Exception {
        when(productRepository.findById(1L)).thenReturn(Optional.of(cuentaCorriente));
        mockMvc.perform(get("/product/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cuenta Corriente"));
    }

    @Test @DisplayName("GET /product/99 retorna 404")
    void get_noExiste_retorna404() throws Exception {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/product/99")).andExpect(status().isNotFound());
    }

    @Test @DisplayName("POST /product retorna 201")
    void post_valido_retorna201() throws Exception {
        when(productRepository.save(any(Product.class))).thenReturn(cuentaCorriente);
        mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cuentaCorriente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CC-001"));
    }

    @Test @DisplayName("DELETE /product/1 retorna 204")
    void delete_existente_retorna204() throws Exception {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);
        mockMvc.perform(delete("/product/1")).andExpect(status().isNoContent());
    }

    @Test @DisplayName("DELETE /product/99 retorna 404")
    void delete_noExiste_retorna404() throws Exception {
        when(productRepository.existsById(99L)).thenReturn(false);
        mockMvc.perform(delete("/product/99")).andExpect(status().isNotFound());
    }
}
