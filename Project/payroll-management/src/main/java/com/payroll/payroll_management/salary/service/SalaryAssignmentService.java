package com.payroll.payroll_management.salary.service;

import com.payroll.payroll_management.employee.entity.Employee;
import com.payroll.payroll_management.employee.repository.EmployeeRepository;
import com.payroll.payroll_management.salary.dto.*;
import com.payroll.payroll_management.salary.entity.*;
import com.payroll.payroll_management.salary.enums.AssignmentStatus;
import com.payroll.payroll_management.salary.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SalaryAssignmentService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeSalaryStructureRepository structureRepository;
    private final EmployeeSalaryStructureRepository assignmentRepository;

    public SalaryAssignmentService(
            EmployeeRepository employeeRepository,
            EmployeeSalaryStructureRepository structureRepository,
            EmployeeSalaryStructureRepository assignmentRepository) {
        this.employeeRepository = employeeRepository;
        this.structureRepository = structureRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public SalaryAssignmentResponse assign(Long employeeId, SalaryAssignmentRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found: " + employeeId));

        if (!employee.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot assign a salary structure to an inactive employee");
        }

        SalaryStructure structure = structureRepository.findById(request.salaryStructureId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salary structure not found: " + request.salaryStructureId())).getSalaryStructure();

        if (!structure.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot assign an inactive salary structure");
        }

        LocalDate effectiveFrom = request.effectiveFrom();
        List<EmployeeSalaryStructure> history =
                assignmentRepository.findByEmployeeIdOrderByEffectiveFromDesc(employeeId);

        if (!history.isEmpty()) {
            EmployeeSalaryStructure latest = history.get(0);

            // Keep assignment history chronological. Do not insert a new
            // assignment before or inside an already-recorded period.
            if (!effectiveFrom.isAfter(latest.getEffectiveFrom())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "New assignment must start after the latest assignment start date");
            }

            if (latest.getEffectiveTo() != null
                    && !effectiveFrom.isAfter(latest.getEffectiveTo())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "New assignment overlaps the latest assignment period");
            }

            // Close the previous open-ended assignment one day before
            // the new assignment starts.
            if (latest.getEffectiveTo() == null) {
                latest.setEffectiveTo(effectiveFrom.minusDays(1));
                latest.setStatus(AssignmentStatus.INACTIVE);
                assignmentRepository.save(latest);
            }
        }

        EmployeeSalaryStructure assignment = new EmployeeSalaryStructure();
        assignment.setEmployee(employee);
        assignment.setSalaryStructure(structure);
        assignment.setEffectiveFrom(effectiveFrom);
        assignment.setStatus(effectiveFrom.isAfter(LocalDate.now())
                ? AssignmentStatus.SCHEDULED
                : AssignmentStatus.ACTIVE);

        return toResponse(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public List<SalaryAssignmentResponse> getHistory(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + employeeId);
        }
        return assignmentRepository.findByEmployeeIdOrderByEffectiveFromDesc(employeeId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SalaryAssignmentResponse getAssignmentForDate(Long employeeId, LocalDate date) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + employeeId);
        }

        return assignmentRepository.findByEmployeeIdOrderByEffectiveFromDesc(employeeId)
                .stream()
                .filter(a -> !date.isBefore(a.getEffectiveFrom()))
                .filter(a -> a.getEffectiveTo() == null || !date.isAfter(a.getEffectiveTo()))
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No salary structure assigned for " + date));
    }

    private SalaryAssignmentResponse toResponse(EmployeeSalaryStructure a) {
        Employee employee = a.getEmployee();
        SalaryStructure structure = a.getSalaryStructure();

        return new SalaryAssignmentResponse(
                a.getId(), employee.getId(), employee.getEmployeeCode(),
                structure.getId(), structure.getStructureCode(),
                structure.getStructureName(), a.getEffectiveFrom(),
                a.getEffectiveTo(), a.getStatus(), a.getAssignedAt());
    }
}
