package com.example.backend.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleDuplicateEmailException_returnsConflictResponse() {
        ResponseEntity<?> response = globalExceptionHandler
                .handleDuplicateEmailException(new DuplicateKeyException("duplicate email"));

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody()).isEqualTo(Map.of(
                "status", 409,
                "message", "Email already exists"
        ));
    }
}
