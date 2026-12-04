package com.unitrack.gpa;

import com.unitrack.gpa.GpaCalculator.CourseScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GpaCalculatorTest {

    // TC-GPA-01: weighted GPA = (4.0*3 + 3.0*1) / (3+1) = 3.75
    @Test
    void weightedGpaUsesCredits() {
        double gpa = GpaCalculator.calculate(List.of(new CourseScore(4.0, 3), new CourseScore(3.0, 1)));
        assertEquals(3.75, gpa, 0.0001);
    }

    // TC-GPA-02: multiple courses with different credits: (4*3 + 2*1.5 + 3*3) / 7.5 = 3.20
    @Test
    void multipleCoursesDifferentCredits() {
        double gpa = GpaCalculator.calculate(List.of(
                new CourseScore(4.0, 3), new CourseScore(2.0, 1.5), new CourseScore(3.0, 3)));
        assertEquals(3.20, gpa, 0.0001);
    }

    // TC-GPA-03: empty list
    @Test
    void emptyListGivesZero() {
        assertEquals(0.0, GpaCalculator.calculate(List.of()), 0.0001);
    }

    // TC-GPA-04: zero total credits must not divide by zero
    @Test
    void zeroTotalCreditsGivesZero() {
        assertEquals(0.0, GpaCalculator.calculate(List.of(new CourseScore(4.0, 0))), 0.0001);
    }

    // TC-GPA-05: invalid data
    @Test
    void negativeCreditOrPointIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> GpaCalculator.calculate(List.of(new CourseScore(4.0, -1))));
        assertThrows(IllegalArgumentException.class, () -> GpaCalculator.calculate(List.of(new CourseScore(-1, 3))));
    }

    // TC-GPA-06: rounding to 2 decimals: (3.25*3 + 3.5*2)/5 = 3.35
    @Test
    void resultIsRoundedToTwoDecimals() {
        assertEquals(3.35, GpaCalculator.calculate(List.of(new CourseScore(3.25, 3), new CourseScore(3.5, 2))), 0.0001);
    }
}
