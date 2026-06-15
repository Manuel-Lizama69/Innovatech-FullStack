package com.paymentchain.customer.exception;

import com.paymentchain.customer.common.BusinessRulesException;
import com.paymentchain.customer.common.ExceptionResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Manejador global de excepciones.
 * Captura todas las excepciones del sistema y las convierte en respuestas HTTP estructuradas.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Circuit Breaker OPEN: el servicio remoto no está disponible
     * y el CB está bloqueando las llamadas para proteger el sistema.
     */
    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<?> handleCircuitBreakerOpen(CallNotPermittedException ex) {
        ExceptionResponse respuesta = new ExceptionResponse(
            "CircuitBreaker",
            "Servicio temporalmente no disponible",
            "503",
            "El circuit breaker está abierto. Servicio: " + ex.getCausingCircuitBreakerName(),
            "/customer"
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(respuesta);
    }

    /**
     * Error HTTP recibido del microservicio remoto (ej: 404, 500 del servicio PRODUCT).
     */
    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<?> handleWebClientResponseException(WebClientResponseException ex) {
        ExceptionResponse respuesta = new ExceptionResponse(
            "Comunicación",
            "Error en servicio externo",
            String.valueOf(ex.getStatusCode().value()),
            ex.getMessage(),
            "/customer"
        );
        return ResponseEntity.status(ex.getStatusCode()).body(respuesta);
    }

    /**
     * Errores de reglas de negocio definidas explícitamente en el sistema.
     */
    @ExceptionHandler(BusinessRulesException.class)
    public ResponseEntity<?> handleBusinessRulesException(BusinessRulesException ex) {
        ExceptionResponse respuesta = new ExceptionResponse(
            "Business",
            ex.getMensaje() != null ? ex.getMensaje() : "Error de negocio",
            ex.getCode(),
            ex.getMessage(),
            "/customer"
        );
        return ResponseEntity.status(ex.getHttpStatus()).body(respuesta);
    }

    /**
     * Último recurso: cualquier excepción no controlada.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception ex) {
        ExceptionResponse respuesta = new ExceptionResponse(
            "Técnico",
            "Error interno del servidor",
            "500",
            ex.getMessage(),
            "/customer"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
    }
}
