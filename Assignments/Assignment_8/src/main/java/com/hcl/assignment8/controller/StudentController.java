package com.hcl.assignment8.controller;

import com.hcl.assignment8.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/{id}/grade")
    public ResponseEntity<Map<String, Object>> getGrade(@PathVariable Long id) {
        try {
            String grade = service.getStudentGrade(id);
            return ResponseEntity.ok(Map.of("studentId", id, "grade", grade));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        }
    }
}
