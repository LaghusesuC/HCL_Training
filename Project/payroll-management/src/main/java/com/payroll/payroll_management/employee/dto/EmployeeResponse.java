package com.payroll.payroll_management.employee.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String department,
        BigDecimal basicSalary,
        LocalDate joiningDate,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
