package com.paymentchain.customer.controller;

import com.paymentchain.customer.common.BusinessRulesException;
import com.paymentchain.customer.entities.Customer;
import com.paymentchain.customer.entities.CustomerProduct;
import com.paymentchain.customer.entities.ProductResponse;
import com.paymentchain.customer.repository.CustomerRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * REST Controller del microservicio Customer.
 *
 * Implementa Circuit Breaker con Resilience4j sobre los métodos que
 * llaman al microservicio PRODUCT via WebClient con balanceo de carga.
 *
 * Estados del Circuit Breaker:
 *   CLOSED     → llamadas normales
 *   OPEN       → bloquea llamadas y ejecuta fallback
 *   HALF_OPEN  → prueba si el servicio remoto se recuperó
 */
@Tag(name = "Customer", description = "API de gestión de clientes")
@RestController
@RequestMapping("/customer")
public class CustomerRestController {

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    // ── GET ALL ─────────────────────────────────────────────────────
    @Operation(summary = "Listar todos los clientes")
    @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente")
    @GetMapping
    public ResponseEntity<List<Customer>> list() {
        return ResponseEntity.ok(customerRepository.findAll());
    }

    // ── GET BY ID ── con Circuit Breaker ────────────────────────────
    @Operation(summary = "Obtener cliente por ID con sus productos enriquecidos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
        @ApiResponse(responseCode = "206", description = "Cliente encontrado pero sin productos (CB abierto)"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
        @ApiResponse(responseCode = "503", description = "Servicio de productos no disponible")
    })
    @GetMapping("/{id}")
    @CircuitBreaker(name = "ErrorBusquedaCliente", fallbackMethod = "fallbackGetCustomer")
    public ResponseEntity<?> get(@PathVariable Long id) throws BusinessRulesException {

        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente con id=" + id + " no encontrado");
        }

        Customer customer = optionalCustomer.get();
        List<CustomerProduct> enrichedProducts = new ArrayList<>();

        // Llama al microservicio PRODUCT por cada producto del cliente.
        // Si falla, el Circuit Breaker intercepta y ejecuta fallbackGetCustomer().
        for (CustomerProduct relation : customer.getProducts()) {
            ProductResponse product = webClientBuilder.build()
                    .get()
                    .uri("http://PRODUCT/product/{id}", relation.getProductId())
                    .retrieve()
                    .bodyToMono(ProductResponse.class)
                    .block();

            if (product != null) {
                relation.setProductName(product.getName());
            }
            enrichedProducts.add(relation);
        }
        customer.setProducts(enrichedProducts);
        return ResponseEntity.ok(customer);
    }

    /**
     * Fallback de ErrorBusquedaCliente.
     * Se activa cuando: el CB está OPEN, hay timeout, o se lanza excepción.
     * Retorna el cliente sin productos enriquecidos (respuesta degradada).
     *
     * REGLA: misma firma del método protegido + Throwable al final.
     */
    public ResponseEntity<?> fallbackGetCustomer(Long id, Throwable ex) {
        Optional<Customer> opt = customerRepository.findById(id);
        if (opt.isPresent()) {
            Customer c = opt.get();
            c.setProducts(new ArrayList<>());
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(c);
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Servicio de productos no disponible. Causa: " + ex.getClass().getSimpleName());
    }

    // ── GET BY NAME ─────────────────────────────────────────────────
    @Operation(summary = "Buscar cliente por nombre exacto")
    @GetMapping("/name/{name}")
    public ResponseEntity<?> getByName(@PathVariable String name) {
        Optional<Customer> opt = customerRepository.findByName(name);
        return opt.<ResponseEntity<?>>map(ResponseEntity::ok)
                  .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                          .body("Cliente '" + name + "' no encontrado"));
    }

    // ── PUT ── con Circuit Breaker ───────────────────────────────────
    @Operation(summary = "Actualizar datos de un cliente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente actualizado"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PutMapping("/{id}")
    @CircuitBreaker(name = "ErrorInsertarCliente", fallbackMethod = "fallbackPutCustomer")
    public ResponseEntity<?> put(@PathVariable Long id, @RequestBody Customer input) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente con id=" + id + " no encontrado");
        }
        Customer existing = optionalCustomer.get();
        existing.setName(input.getName());
        existing.setPhone(input.getPhone());
        existing.setSurname(input.getSurname());
        existing.setAdress(input.getAdress());
        existing.setIban(input.getIban());
        return ResponseEntity.ok(customerRepository.save(existing));
    }

    /** Fallback de ErrorInsertarCliente */
    public ResponseEntity<?> fallbackPutCustomer(Long id, Customer input, Throwable ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("No fue posible actualizar el cliente ahora. Intente más tarde.");
    }

    // ── POST ─────────────────────────────────────────────────────────
    @Operation(summary = "Crear un nuevo cliente")
    @ApiResponse(responseCode = "201", description = "Cliente creado")
    @PostMapping
    @Transactional
    public ResponseEntity<?> post(@RequestBody Customer input) {
        if (input.getProducts() != null) {
            input.getProducts().forEach(p -> p.setCustomer(input));
        }
        Customer saved = customerRepository.save(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ── DELETE ───────────────────────────────────────────────────────
    @Operation(summary = "Eliminar un cliente por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cliente eliminado"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!customerRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Cliente con id=" + id + " no encontrado");
        }
        customerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
