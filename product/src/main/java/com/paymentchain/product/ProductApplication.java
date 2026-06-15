package com.paymentchain.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microservicio PRODUCT de PaymentChain.
 * Puerto: 8083
 * Se registra en Eureka con el nombre "PRODUCT" (mayusculas).
 * El microservicio CUSTOMER llama a este servicio via WebClient
 * para enriquecer los nombres de productos de cada cliente.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ProductApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }
}
