package com.payroll.payroll_management.salary.controller;

import com.payroll.payroll_management.salary.dto.*;
import com.payroll.payroll_management.salary.service.SalaryStructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/salary-structures")
@Tag(name = "Salary Structures", description = "Create and manage salary structures")
public class SalaryStructureController {

    private final SalaryStructureService service;

    public SalaryStructureController(SalaryStructureService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create salary structure with components")
    public ResponseEntity<SalaryStructureResponse> create(
            @Valid @RequestBody SalaryStructureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get salary structure by ID")
    public ResponseEntity<SalaryStructureResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    @Operation(summary = "List salary structures with pagination and sorting")
    public ResponseEntity<Page<SalaryStructureResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(service.getAll(page, size, sortBy, direction));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an unassigned salary structure")
    public ResponseEntity<SalaryStructureResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SalaryStructureRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate salary structure")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}

