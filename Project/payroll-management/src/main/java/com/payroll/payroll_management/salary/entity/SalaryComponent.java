package com.payroll.payroll_management.salary.entity;

import com.payroll.payroll_management.salary.enums.CalculationType;
import com.payroll.payroll_management.salary.enums.ComponentType;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salary_components",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_structure_component_code",
                columnNames = {"salary_structure_id", "component_code"}))
public class SalaryComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "component_code", nullable = false, length = 30)
    private String componentCode;

    @Column(nullable = false, length = 100)
    private String componentName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ComponentType componentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CalculationType calculationType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal value;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salary_structure_id", nullable = false)
    private SalaryStructure salaryStructure;

    public SalaryComponent() {}

    public Long getId() { return id; }
    public String getComponentCode() { return componentCode; }
    public void setComponentCode(String componentCode) { this.componentCode = componentCode; }
    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public CalculationType getCalculationType() { return calculationType; }
    public void setCalculationType(CalculationType calculationType) { this.calculationType = calculationType; }
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
    public SalaryStructure getSalaryStructure() { return salaryStructure; }
    public void setSalaryStructure(SalaryStructure salaryStructure) { this.salaryStructure = salaryStructure; }
}
