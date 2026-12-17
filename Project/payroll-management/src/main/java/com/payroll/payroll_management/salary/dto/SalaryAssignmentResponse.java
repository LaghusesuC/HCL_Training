package com.payroll.payroll_management.salary.dto;

import com.payroll.payroll_management.salary.enums.AssignmentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SalaryAssignmentResponse(
        Long id,
        Long employeeId,
        String employeeCode,
        Long salaryStructureId,
        String structureCode,
        String structureName,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        AssignmentStatus status,
        LocalDateTime assignedAt
) {}