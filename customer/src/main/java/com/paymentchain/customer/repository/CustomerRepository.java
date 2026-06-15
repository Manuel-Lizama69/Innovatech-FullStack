package com.paymentchain.customer.repository;

import com.paymentchain.customer.entities.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para Customer.
 * Patron Repository: abstrae el acceso a datos de la lógica de negocio.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Buscar cliente por nombre exacto */
    Optional<Customer> findByName(String name);

    /** Buscar cliente por IBAN */
    Optional<Customer> findByIban(String iban);

    /** Buscar clientes cuyo nombre contenga el texto (case-insensitive) */
    List<Customer> findByNameContainingIgnoreCase(String name);

    /** Verificar si existe un cliente con ese IBAN */
    boolean existsByIban(String iban);
}
