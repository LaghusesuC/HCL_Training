package com.payroll.payroll_management.salary.repository;

import com.payroll.payroll_management.salary.entity.EmployeeSalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeSalaryStructureRepository
        extends JpaRepository<EmployeeSalaryStructure, Long> {

    List<EmployeeSalaryStructure> findByEmployeeIdOrderByEffectiveFromDesc(Long employeeId);

    boolean existsBySalaryStructureId(Long salaryStructureId);
}
