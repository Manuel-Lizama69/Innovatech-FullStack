package com.paymentchain.customer;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.netflix.eureka.EurekaClientAutoConfiguration;
import org.springframework.cloud.netflix.eureka.EurekaDiscoveryClientConfiguration;
import org.springframework.test.context.ActiveProfiles;

/**
 * Prueba de integración: verifica que el contexto completo de Spring Boot
 * carga correctamente (JPA, WebClient, Circuit Breaker, etc.).
 *
 * Se excluye Eureka para que el test funcione sin servidor de descubrimiento.
 */
@SpringBootTest
@ActiveProfiles("test")
@ImportAutoConfiguration(exclude = {
    EurekaClientAutoConfiguration.class,
    EurekaDiscoveryClientConfiguration.class
})
class CustomerApplicationTests {

    @Test
    void contextLoads() {
        // Si este test pasa: JPA, H2, WebClient, Resilience4j y Swagger
        // levantaron sin errores de configuración.
    }
}
