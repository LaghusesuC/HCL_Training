package com.hcl.day30.dto;

import com.hcl.day30.validation.ValidIsbn;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BookRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 100, message = "Title must be 2–100 characters")
        String title,

        @NotBlank(message = "Author is required")
        String author,

        @ValidIsbn
        String isbn,

        @Positive(message = "Price must be greater than 0")
        double price,

        @Email(message = "Publisher email must be valid")
        String publisherEmail,

        @Future(message = "Release date must be in the future")
        LocalDate releaseDate
) {}
