package com.hcl.assignment6.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record StudentPatchRequest(
        String name,
        @Email(message = "Invalid email format") String email,
        String department,
        @Min(value = 0, message = "Marks must be >= 0") @Max(value = 100, message = "Marks must be <= 100") Integer marks
) {}
