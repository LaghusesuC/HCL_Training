package com.payroll.payroll_management.salary.dto;

import com.payroll.payroll_management.salary.enums.CalculationType;
import com.payroll.payroll_management.salary.enums.ComponentType;
import java.math.BigDecimal;

public record SalaryComponentResponse(
        Long id,
        String componentCode,
        String componentName,
        ComponentType componentType,
        CalculationType calculationType,
        BigDecimal value
) {}
