package com.payroll.payroll_management.salary.service;

import com.payroll.payroll_management.salary.dto.*;
import com.payroll.payroll_management.salary.entity.*;
import com.payroll.payroll_management.salary.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class SalaryStructureService {

    private final SalaryStructureRepository structureRepository;
    private final EmployeeSalaryStructureRepository assignmentRepository;

    public SalaryStructureService(
            SalaryStructureRepository structureRepository,
            EmployeeSalaryStructureRepository assignmentRepository) {
        this.structureRepository = structureRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public SalaryStructureResponse create(SalaryStructureRequest request) {
        if (structureRepository.existsByStructureCodeIgnoreCase(request.structureCode().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Salary structure code already exists");
        }

        SalaryStructure structure = new SalaryStructure();
        structure.setStructureCode(request.structureCode().trim());
        structure.setStructureName(request.structureName().trim());
        structure.setDescription(request.description());

        for (SalaryComponentRequest componentRequest : request.components()) {
            structure.addComponent(toEntity(componentRequest));
        }

        validateUniqueComponentCodes(request.components());
        return toResponse(structureRepository.save(structure));
    }

    @Transactional(readOnly = true)
    public SalaryStructureResponse getById(Long id) {
        return toResponse(findStructure(id));
    }

    @Transactional(readOnly = true)
    public Page<SalaryStructureResponse> getAll(int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
        List<String> allowed = List.of("id", "structureCode", "structureName", "createdAt");
        if (!allowed.contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
        }

        Sort sort;
        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Direction must be asc or desc");
        }

        return structureRepository.findAll(PageRequest.of(page, size, sort))
                .map(this::toResponse);
    }

    public SalaryStructureResponse update(Long id, SalaryStructureRequest request) {
        SalaryStructure structure = findStructure(id);
        ensureNotAssigned(id);

        if (!structure.getStructureCode().equalsIgnoreCase(request.structureCode().trim())
                && structureRepository.existsByStructureCodeIgnoreCase(request.structureCode().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Salary structure code already exists");
        }

        validateUniqueComponentCodes(request.components());

        structure.setStructureCode(request.structureCode().trim());
        structure.setStructureName(request.structureName().trim());
        structure.setDescription(request.description());

        structure.clearComponents();
        for (SalaryComponentRequest componentRequest : request.components()) {
            structure.addComponent(toEntity(componentRequest));
        }

        return toResponse(structureRepository.save(structure));
    }

    public void deactivate(Long id) {
        SalaryStructure structure = findStructure(id);
        structure.setActive(false);
        structureRepository.save(structure);
    }

    private void ensureNotAssigned(Long id) {
        if (assignmentRepository.existsBySalaryStructureId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This structure has assignment history. Create a new structure instead of modifying it."
            );
        }
    }

    private SalaryStructure findStructure(Long id) {
        return structureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salary structure not found: " + id));
    }

    private SalaryComponent toEntity(SalaryComponentRequest request) {
        SalaryComponent component = new SalaryComponent();
        component.setComponentCode(request.componentCode().trim());
        component.setComponentName(request.componentName().trim());
        component.setComponentType(request.componentType());
        component.setCalculationType(request.calculationType());
        component.setValue(request.value());
        return component;
    }

    private void validateUniqueComponentCodes(List<SalaryComponentRequest> components) {
        long distinct = components.stream()
                .map(c -> c.componentCode().trim().toLowerCase())
                .distinct()
                .count();
        if (distinct != components.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Duplicate component codes in the same salary structure");
        }
    }

    private SalaryStructureResponse toResponse(SalaryStructure structure) {
        List<SalaryComponentResponse> components = structure.getComponents().stream()
                .map(c -> new SalaryComponentResponse(
                        c.getId(), c.getComponentCode(), c.getComponentName(),
                        c.getComponentType(), c.getCalculationType(), c.getValue()))
                .toList();

        return new SalaryStructureResponse(
                structure.getId(), structure.getStructureCode(),
                structure.getStructureName(), structure.getDescription(),
                structure.isActive(), components, structure.getCreatedAt());
    }
}
