package com.hcl.assignment8.repository;

import com.hcl.assignment8.model.Student;
import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(Long id);
    Student save(Student student);
}
