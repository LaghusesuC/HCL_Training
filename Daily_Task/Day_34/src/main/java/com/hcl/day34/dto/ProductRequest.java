package com.hcl.day34.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

// Fixed Issue #1 & #4: Separate validated DTO instead of exposing entity
public record ProductRequest(
        @NotBlank(message = "Product name is required") String name,
        @Positive(message = "Price must be greater than 0") BigDecimal price
) {}
