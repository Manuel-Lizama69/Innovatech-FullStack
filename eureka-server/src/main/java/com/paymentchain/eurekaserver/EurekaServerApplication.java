package com.paymentchain.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de descubrimiento de servicios Eureka.
 * Puerto: 8761
 * Dashboard: http://localhost:8761
 *
 * Todos los microservicios (customer, product) se registran aquí
 * al iniciar. El API Gateway consulta este registro para resolver
 * nombres lógicos (CUSTOMER, PRODUCT) a IPs y puertos reales.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
