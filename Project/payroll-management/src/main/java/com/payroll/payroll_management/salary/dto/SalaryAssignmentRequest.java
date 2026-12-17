package com.payroll.payroll_management.salary.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record SalaryAssignmentRequest(
        @NotNull @Positive Long salaryStructureId,
        @NotNull LocalDate effectiveFrom
) {}
