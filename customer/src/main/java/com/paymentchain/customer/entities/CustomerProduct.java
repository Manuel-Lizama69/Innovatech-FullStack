package com.paymentchain.customer.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Relación entre un Customer y un producto (almacenado en el microservicio PRODUCT).
 * Solo persiste el productId; el nombre se enriquece en tiempo real vía WebClient.
 */
@Schema(description = "Producto contratado por el cliente")
@Entity
@Data
@Table(name = "customer_products")
public class CustomerProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Schema(description = "ID del producto en el microservicio PRODUCT", example = "10")
    @Column(name = "product_id", nullable = false)
    private long productId;

    @Schema(description = "Nombre del producto (enriquecido en tiempo real, no persistido)")
    @Transient
    private String productName;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, targetEntity = Customer.class)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}
