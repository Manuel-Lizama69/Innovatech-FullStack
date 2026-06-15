package com.paymentchain.product.repository;

import com.paymentchain.product.entities.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Patron Repository: abstrae el acceso a datos de la logica de negocio.
 * Spring Data genera la implementacion automaticamente en tiempo de ejecucion.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByCode(String code);
    boolean existsByCode(String code);
}
