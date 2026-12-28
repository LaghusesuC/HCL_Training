package com.hcl.assignment8;

import com.hcl.assignment8.service.GradeCalculator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest(name = "marks={0} -> grade={1}")
    @CsvSource({
            "0,   F",
            "49,  F",
            "50,  B",
            "74,  B",
            "75,  A",
            "100, A"
    })
    void calculateGradeHandlesBoundaryMarks(int marks, String expectedGrade) {
        assertEquals(expectedGrade, calculator.calculateGrade(marks));
    }

    @ParameterizedTest(name = "invalid marks={0} throws IllegalArgumentException")
    @ValueSource(ints = {-1, 101})
    void calculateGradeRejectsOutOfRangeMarks(int invalidMarks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(invalidMarks));
    }
}
