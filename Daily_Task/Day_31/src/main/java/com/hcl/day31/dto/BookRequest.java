package com.hcl.day31.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request payload to create a new book")
public record BookRequest(
        @Schema(description = "Title of the book", example = "Effective Java")
        @NotBlank(message = "Title is required")
        String title,

        @Schema(description = "Author full name", example = "Joshua Bloch")
        @NotBlank(message = "Author is required")
        String author,

        @Schema(description = "Book price in INR", example = "550.0")
        @Positive(message = "Price must be greater than 0")
        double price
) {}
