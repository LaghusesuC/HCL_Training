package com.payroll.payroll_management.salary.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record SalaryStructureRequest(
        @NotBlank @Size(max = 50) String structureCode,
        @NotBlank @Size(max = 100) String structureName,
        @Size(max = 500) String description,
        @NotEmpty List<@Valid SalaryComponentRequest> components
) {}

