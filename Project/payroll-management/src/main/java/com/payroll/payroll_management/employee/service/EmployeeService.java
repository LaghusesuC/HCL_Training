package com.payroll.payroll_management.employee.service;

import com.payroll.payroll_management.employee.dto.EmployeeRequest;
import com.payroll.payroll_management.employee.dto.EmployeeResponse;
import com.payroll.payroll_management.employee.entity.Employee;
import com.payroll.payroll_management.employee.repository.EmployeeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {

        if (employeeRepository.existsByEmployeeCode(
                request.employeeCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Employee code already exists"
            );
        }

        if (employeeRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists"
            );
        }

        Employee employee = new Employee();
        mapRequestToEntity(request, employee);

        return mapToResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        List<String> allowedFields = List.of(
                "id",
                "employeeCode",
                "firstName",
                "lastName",
                "email",
                "department",
                "basicSalary",
                "joiningDate"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field"
            );
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : null;

        if (sort == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findAll(pageable)
                .map(this::mapToResponse);
    }


    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(
            String search,
            String department,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        List<String> allowedFields = List.of(
                "id", "employeeCode", "firstName",
                "lastName", "email", "department",
                "basicSalary", "joiningDate"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sort field"
            );
        }

        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }

        Specification<Employee> specification =
                (root, query, cb) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    // Search by employee code, first name,
                    // last name or email
                    if (search != null && !search.isBlank()) {

                        String keyword = "%"
                                + search.trim().toLowerCase(Locale.ROOT)
                                + "%";

                        Predicate code = cb.like(
                                cb.lower(root.get("employeeCode")), keyword
                        );

                        Predicate firstName = cb.like(
                                cb.lower(root.get("firstName")), keyword
                        );

                        Predicate lastName = cb.like(
                                cb.lower(root.get("lastName")), keyword
                        );

                        Predicate email = cb.like(
                                cb.lower(root.get("email")), keyword
                        );

                        predicates.add(
                                cb.or(code, firstName, lastName, email)
                        );
                    }

                    // Department filter
                    if (department != null && !department.isBlank()) {
                        predicates.add(
                                cb.equal(
                                        cb.lower(root.get("department")),
                                        department.trim().toLowerCase(Locale.ROOT)
                                )
                        );
                    }

                    // Active / inactive filter
                    if (active != null) {
                        predicates.add(
                                cb.equal(root.get("active"), active)
                        );
                    }

                    return cb.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }


    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = findEmployee(id);
        return mapToResponse(employee);
    }

    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        Employee employee = findEmployee(id);

        employeeRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists"
                    );
                });

        mapRequestToEntity(request, employee);

        return mapToResponse(employeeRepository.save(employee));
    }

    public void deleteEmployee(Long id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found: " + id
                ));
    }

    private void mapRequestToEntity(
            EmployeeRequest request, Employee employee) {

        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setBasicSalary(request.basicSalary());
        employee.setJoiningDate(request.joiningDate());
    }

    private EmployeeResponse mapToResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getBasicSalary(),
                employee.getJoiningDate(),
                employee.isActive(),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }
}
