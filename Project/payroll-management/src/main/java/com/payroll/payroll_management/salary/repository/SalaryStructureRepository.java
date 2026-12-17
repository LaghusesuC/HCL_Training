package com.payroll.payroll_management.salary.repository;

import com.payroll.payroll_management.salary.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {
    Optional<SalaryStructure> findByStructureCodeIgnoreCase(String structureCode);
    boolean existsByStructureCodeIgnoreCase(String structureCode);
}
