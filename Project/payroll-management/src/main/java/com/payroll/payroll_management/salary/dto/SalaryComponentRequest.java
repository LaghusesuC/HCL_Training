package com.payroll.payroll_management.salary.dto;

import com.payroll.payroll_management.salary.enums.CalculationType;
import com.payroll.payroll_management.salary.enums.ComponentType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SalaryComponentRequest(
        @NotBlank @Size(max = 30) String componentCode,
        @NotBlank @Size(max = 100) String componentName,
        @NotNull ComponentType componentType,
        @NotNull CalculationType calculationType,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2)
        BigDecimal value
) {}
