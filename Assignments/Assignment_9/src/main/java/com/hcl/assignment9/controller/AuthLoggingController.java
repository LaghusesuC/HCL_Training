package com.hcl.assignment9.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthLoggingController {

    private static final Logger log = LoggerFactory.getLogger(AuthLoggingController.class);

    public record LoginRequest(
            @NotBlank(message = "Username is required") String username,
            @NotBlank(message = "Password is required") String password,
            String token
    ) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        // Sanitized log: NEVER log password, token, or unnecessary PII
        log.info("Login request received for userId={} (credentials redacted)", maskUser(request.username()));

        if ("fail".equalsIgnoreCase(request.username())) {
            log.error("Authentication service failure for userId={}: downstream user store unavailable",
                    maskUser(request.username()));
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Authentication service temporarily unavailable"));
        }

        log.info("Login succeeded for userId={}", maskUser(request.username()));
        return ResponseEntity.ok(Map.of("status", "AUTHENTICATED"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String field = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "unknown"
                : ex.getBindingResult().getFieldErrors().get(0).getField();
        log.warn("Validation failure on login request: invalid field '{}'", field);
        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid input for field: " + field));
    }

    private String maskUser(String username) {
        if (username == null || username.length() <= 2) return "***";
        return username.substring(0, 2) + "***";
    }
}
