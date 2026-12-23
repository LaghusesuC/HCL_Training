package com.hcl.day31.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Book details returned by the API")
public record BookResponse(
        @Schema(description = "Unique book ID", example = "1")
        Long id,

        @Schema(description = "Title of the book", example = "Clean Code")
        String title,

        @Schema(description = "Author full name", example = "Robert Martin")
        String author,

        @Schema(description = "Book price in INR", example = "450.0")
        double price
) {}
