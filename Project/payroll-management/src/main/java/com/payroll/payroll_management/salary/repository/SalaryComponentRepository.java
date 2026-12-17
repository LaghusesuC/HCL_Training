package com.payroll.payroll_management.salary.repository;

import com.payroll.payroll_management.salary.entity.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, Long> {
    List<SalaryComponent> findBySalaryStructureId(Long structureId);
    Optional<SalaryComponent> findByIdAndSalaryStructureId(Long componentId, Long structureId);
    boolean existsBySalaryStructureIdAndComponentCodeIgnoreCase(Long structureId, String componentCode);
}
