package com.paymentchain.product.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entidad Product.
 * Representa un producto financiero del sistema PaymentChain
 * (cuenta corriente, tarjeta de credito, prestamo, etc.).
 *
 * El microservicio CUSTOMER consulta /product/{id} para obtener
 * el nombre del producto dado un productId.
 */
@Schema(description = "Producto financiero disponible en el sistema")
@Entity
@Data
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Schema(description = "Nombre del producto", example = "Cuenta Corriente")
    @Column(nullable = false, length = 100)
    private String name;

    @Schema(description = "Codigo unico del producto", example = "CC-001")
    @Column(unique = true, nullable = false, length = 20)
    private String code;

    @Schema(description = "Descripcion del producto")
    @Column(length = 300)
    private String description;
}
