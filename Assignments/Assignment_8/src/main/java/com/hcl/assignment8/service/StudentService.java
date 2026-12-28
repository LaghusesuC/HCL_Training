package com.hcl.assignment8.service;

import com.hcl.assignment8.model.Student;
import com.hcl.assignment8.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository repository, GradeCalculator gradeCalculator) {
        this.repository = repository;
        this.gradeCalculator = gradeCalculator;
    }

    public String getStudentGrade(Long id) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));
        return gradeCalculator.calculateGrade(student.marks());
    }

    public Student registerStudent(Student student) {
        if (student == null || student.name() == null || student.name().isBlank()) {
            throw new IllegalArgumentException("Student name is required");
        }
        gradeCalculator.calculateGrade(student.marks()); // validates marks 0..100
        return repository.save(student);
    }
}
