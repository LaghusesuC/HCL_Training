package Assignments.Assignment_4.src.main.java.com.hcl.assignment4;

import java.util.List;

public class GradeCalculator {

    public double calculateAverage(List<Integer> marks) {
        if (marks == null || marks.isEmpty()) {
            throw new IllegalArgumentException("Marks list must not be null or empty");
        }
        int sum = 0;
        for (int mark : marks) {
            sum += mark;
        }
        // Fixed logical defect: cast sum to double to avoid integer division truncation
        return (double) sum / marks.size();
    }

    public String getGrade(double average) {
        if (average >= 90)
            return "A+";
        if (average >= 75)
            return "A";
        if (average >= 50)
            return "B";
        return "F";
    }
}
