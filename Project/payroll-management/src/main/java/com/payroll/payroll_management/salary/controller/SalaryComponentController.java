package com.payroll.payroll_management.salary.controller;

import com.payroll.payroll_management.salary.dto.SalaryComponentRequest;
import com.payroll.payroll_management.salary.dto.SalaryComponentResponse;
import com.payroll.payroll_management.salary.service.SalaryComponentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/salary-structures/{structureId}/components")
@Tag(name = "Salary Components", description = "Manage components in an unassigned salary structure")
public class SalaryComponentController {

    private final SalaryComponentService service;

    public SalaryComponentController(SalaryComponentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Add component to a salary structure")
    public ResponseEntity<SalaryComponentResponse> add(
            @PathVariable Long structureId,
            @Valid @RequestBody SalaryComponentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(structureId, request));
    }

    @PutMapping("/{componentId}")
    @Operation(summary = "Update a salary component")
    public ResponseEntity<SalaryComponentResponse> update(
            @PathVariable Long structureId,
            @PathVariable Long componentId,
            @Valid @RequestBody SalaryComponentRequest request) {
        return ResponseEntity.ok(service.update(structureId, componentId, request));
    }

    @DeleteMapping("/{componentId}")
    @Operation(summary = "Delete a salary component")
    public ResponseEntity<Void> delete(
            @PathVariable Long structureId,
            @PathVariable Long componentId) {
        service.delete(structureId, componentId);
        return ResponseEntity.noContent().build();
    }
}
