package com.hcl.assignment8.service;

import org.springframework.stereotype.Component;

@Component
public class GradeCalculator {

    public String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        if (marks >= 75) return "A";
        if (marks >= 50) return "B";
        return "F";
    }
}
