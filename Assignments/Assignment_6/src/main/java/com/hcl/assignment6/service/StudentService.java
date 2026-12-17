package com.hcl.assignment6.service;

import com.hcl.assignment6.dto.StudentPatchRequest;
import com.hcl.assignment6.dto.StudentRequest;
import com.hcl.assignment6.dto.StudentResponse;
import com.hcl.assignment6.entity.Student;
import com.hcl.assignment6.exception.StudentNotFoundException;
import com.hcl.assignment6.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public StudentResponse create(StudentRequest req) {
        Student saved = repository.save(new Student(null, req.name(), req.email(), req.department(), req.marks()));
        return toResponse(saved);
    }

    public StudentResponse update(Long id, StudentRequest req) {
        Student existing = findEntity(id);
        existing.setName(req.name());
        existing.setEmail(req.email());
        existing.setDepartment(req.department());
        existing.setMarks(req.marks());
        return toResponse(repository.save(existing));
    }

    public StudentResponse patch(Long id, StudentPatchRequest req) {
        Student existing = findEntity(id);
        if (req.name() != null && !req.name().isBlank()) existing.setName(req.name());
        if (req.email() != null && !req.email().isBlank()) existing.setEmail(req.email());
        if (req.department() != null && !req.department().isBlank()) existing.setDepartment(req.department());
        if (req.marks() != null) existing.setMarks(req.marks());
        return toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new StudentNotFoundException(id);
        }
    }

    private Student findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getDepartment(), s.getMarks());
    }
}
