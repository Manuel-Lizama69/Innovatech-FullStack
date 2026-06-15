package com.paymentchain.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway de PaymentChain.
 * Puerto: 8090
 *
 * Unico punto de entrada para todas las peticiones externas.
 * Enruta usando nombres logicos registrados en Eureka:
 *   /api/customer/** → lb://CUSTOMER  (puerto 8080)
 *   /api/product/**  → lb://PRODUCT   (puerto 8083)
 *
 * lb:// = Load Balanced: el Gateway pregunta a Eureka
 * que instancias estan disponibles y distribuye la carga.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
