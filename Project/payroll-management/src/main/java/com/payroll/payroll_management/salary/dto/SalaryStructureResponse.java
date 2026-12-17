package com.payroll.payroll_management.salary.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SalaryStructureResponse(
        Long id,
        String structureCode,
        String structureName,
        String description,
        boolean active,
        List<SalaryComponentResponse> components,
        LocalDateTime createdAt
) {}
