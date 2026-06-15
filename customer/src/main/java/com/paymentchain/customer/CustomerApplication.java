package com.paymentchain.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Punto de entrada del microservicio Customer.
 * 
 * @EnableDiscoveryClient registra el servicio en Eureka.
 * El WebClient con @LoadBalanced permite resolver nombres de servicio
 * (ej: "PRODUCT") a través del registro de Eureka.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class CustomerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerApplication.class, args);
    }

    /**
     * Bean WebClient con balanceo de carga.
     * Permite usar nombres lógicos como "http://PRODUCT/product/1"
     * en lugar de IPs y puertos directos.
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
