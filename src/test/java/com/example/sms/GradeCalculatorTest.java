package com.example.sms;

import com.example.sms.util.GradeCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    @Test
    void percentageIsRoundedToTwoDecimals() {
        assertEquals(66.67, GradeCalculator.percentage(200, 300));
    }

    @Test
    void percentageIsZeroWhenMaxIsZero() {
        assertEquals(0.0, GradeCalculator.percentage(10, 0));
    }

    @Test
    void gradesFollowTheBoundaries() {
        assertEquals("A+", GradeCalculator.grade(90));
        assertEquals("A", GradeCalculator.grade(85));
        assertEquals("B", GradeCalculator.grade(70));
        assertEquals("C", GradeCalculator.grade(65));
        assertEquals("D", GradeCalculator.grade(50));
        assertEquals("F", GradeCalculator.grade(49.99));
    }
}
