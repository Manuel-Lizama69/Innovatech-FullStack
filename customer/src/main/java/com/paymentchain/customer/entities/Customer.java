package com.paymentchain.customer.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * Entidad Customer.
 * Representa un cliente del sistema PaymentChain.
 */
@Schema(description = "Entidad que representa un cliente del sistema")
@Data
@Entity
@Table(name = "customers")
public class Customer {

    @Schema(description = "Identificador único del cliente", example = "1")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Schema(description = "Nombre del cliente", example = "Juan")
    @Column(nullable = false, length = 100)
    private String name;

    @Schema(description = "Apellido del cliente", example = "Pérez")
    @Column(length = 100)
    private String surname;

    @Schema(description = "Teléfono de contacto", example = "+56912345678")
    @Column(length = 20)
    private String phone;

    @Schema(description = "Número IBAN de cuenta bancaria", example = "ES7620770024003102575766")
    @Column(unique = true, length = 34)
    private String iban;

    @Schema(description = "Dirección del cliente")
    @Column(length = 200)
    private String adress;  // mantenemos el nombre original del proyecto

    @Schema(description = "Lista de productos contratados por el cliente")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @OneToMany(
        fetch        = FetchType.LAZY,
        mappedBy     = "customer",
        cascade      = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<CustomerProduct> products = new ArrayList<>();

    @Schema(description = "Transacciones del cliente (obtenidas en tiempo real)")
    @Transient
    private List<?> transactions;
}
