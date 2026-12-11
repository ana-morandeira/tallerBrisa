package com.trivium.tallerbrisa.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFoundReturns404WithMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Producto no encontrado: missing");

        ResponseEntity<Map<String, String>> response = handler.handleNotFound(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("message", "Producto no encontrado: missing");
    }

    @Test
    void handleTooManyRequestsReturns429WithMessage() {
        TooManyRequestsException exception = new TooManyRequestsException("Demasiados pedidos");

        ResponseEntity<Map<String, String>> response = handler.handleTooManyRequests(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getBody()).containsEntry("message", "Demasiados pedidos");
    }
}
