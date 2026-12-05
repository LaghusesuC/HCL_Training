package com.hcl.assignment4;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    void calculateAveragePreservesDecimalPrecision() {
        double avg = calculator.calculateAverage(List.of(85, 90, 91));
        assertEquals(88.666, avg, 0.01);
    }

    @Test
    void getGradeMapsCorrectly() {
        assertEquals("A+", calculator.getGrade(92.0));
        assertEquals("A", calculator.getGrade(80.0));
        assertEquals("B", calculator.getGrade(60.0));
        assertEquals("F", calculator.getGrade(40.0));
    }

    @Test
    void calculateAverageThrowsOnEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateAverage(List.of()));
    }
}
