package com.payroll.payroll_management.salary.service;

import com.payroll.payroll_management.salary.dto.*;
import com.payroll.payroll_management.salary.entity.*;
import com.payroll.payroll_management.salary.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SalaryComponentService {

    private final SalaryStructureRepository structureRepository;
    private final SalaryComponentRepository componentRepository;
    private final EmployeeSalaryStructureRepository assignmentRepository;

    public SalaryComponentService(
            SalaryStructureRepository structureRepository,
            SalaryComponentRepository componentRepository,
            EmployeeSalaryStructureRepository assignmentRepository) {
        this.structureRepository = structureRepository;
        this.componentRepository = componentRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public SalaryComponentResponse add(Long structureId, SalaryComponentRequest request) {
        SalaryStructure structure = findEditableStructure(structureId);
        if (componentRepository.existsBySalaryStructureIdAndComponentCodeIgnoreCase(
                structureId, request.componentCode().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Component code already exists in this structure");
        }

        SalaryComponent component = toEntity(request);
        structure.addComponent(component);
        structureRepository.save(structure);
        return toResponse(component);
    }

    public SalaryComponentResponse update(Long structureId, Long componentId,
                                          SalaryComponentRequest request) {
        findEditableStructure(structureId);
        SalaryComponent component = componentRepository
                .findByIdAndSalaryStructureId(componentId, structureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salary component not found"));

        componentRepository.findBySalaryStructureId(structureId).stream()
                .filter(c -> !c.getId().equals(componentId))
                .filter(c -> c.getComponentCode().equalsIgnoreCase(request.componentCode().trim()))
                .findAny()
                .ifPresent(c -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Component code already exists");
                });

        apply(request, component);
        return toResponse(componentRepository.save(component));
    }

    public void delete(Long structureId, Long componentId) {
        SalaryStructure structure = findEditableStructure(structureId);
        SalaryComponent component = componentRepository
                .findByIdAndSalaryStructureId(componentId, structureId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salary component not found"));

        if (structure.getComponents().size() <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A salary structure must contain at least one component");
        }

        structure.removeComponent(component);
        structureRepository.save(structure);
    }

    private SalaryStructure findEditableStructure(Long id) {
        SalaryStructure structure = structureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Salary structure not found: " + id));

        if (!structure.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inactive salary structure cannot be modified");
        }
        if (assignmentRepository.existsBySalaryStructureId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Structure has assignment history and cannot be modified");
        }
        return structure;
    }

    private SalaryComponent toEntity(SalaryComponentRequest request) {
        SalaryComponent component = new SalaryComponent();
        apply(request, component);
        return component;
    }

    private void apply(SalaryComponentRequest request, SalaryComponent component) {
        component.setComponentCode(request.componentCode().trim());
        component.setComponentName(request.componentName().trim());
        component.setComponentType(request.componentType());
        component.setCalculationType(request.calculationType());
        component.setValue(request.value());
    }

    private SalaryComponentResponse toResponse(SalaryComponent c) {
        return new SalaryComponentResponse(c.getId(), c.getComponentCode(),
                c.getComponentName(), c.getComponentType(),
                c.getCalculationType(), c.getValue());
    }
}
