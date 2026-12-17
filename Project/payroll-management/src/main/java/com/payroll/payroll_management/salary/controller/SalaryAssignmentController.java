package com.payroll.payroll_management.salary.controller;

import com.payroll.payroll_management.salary.dto.*;
import com.payroll.payroll_management.salary.service.SalaryAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employees/{employeeId}/salary-assignments")
@Tag(name = "Employee Salary Assignments", description = "Assign salary structures and view assignment history")
public class SalaryAssignmentController {

    private final SalaryAssignmentService service;

    public SalaryAssignmentController(SalaryAssignmentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Assign a salary structure to an employee")
    public ResponseEntity<SalaryAssignmentResponse> assign(
            @PathVariable Long employeeId,
            @Valid @RequestBody SalaryAssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.assign(employeeId, request));
    }

    @GetMapping
    @Operation(summary = "Get employee salary assignment history")
    public ResponseEntity<List<SalaryAssignmentResponse>> history(
            @PathVariable Long employeeId) {
        return ResponseEntity.ok(service.getHistory(employeeId));
    }

    @GetMapping("/current")
    @Operation(summary = "Get salary assignment effective on a date")
    public ResponseEntity<SalaryAssignmentResponse> current(
            @PathVariable Long employeeId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate effectiveDate = date == null ? LocalDate.now() : date;
        return ResponseEntity.ok(service.getAssignmentForDate(employeeId, effectiveDate));
    }
}
