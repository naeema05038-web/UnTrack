package com.unitrack.gpa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Equivalence classes + boundary values for marks -> grade. NOTE: expected values follow the PLACEHOLDER scale in GradeScale. */
class GradeScaleTest {

    private GradeScale scale;

    @BeforeEach
    void setUp() {
        scale = new GradeScale();
    }

    // TC-GR-01 .. : valid boundary marks and the grade/point they must give
    @ParameterizedTest(name = "marks {0} -> grade {1}, point {2}")
    @CsvSource({
            "0,   F,  0.00",
            "1,   F,  0.00",
            "39.99, F, 0.00",
            "40,  D,  2.00",
            "79.99, A, 3.75",
            "80,  A+, 4.00",
            "99,  A+, 4.00",
            "100, A+, 4.00"
    })
    void validMarksGiveExpectedGrade(double marks, String grade, double point) {
        assertEquals(grade, scale.gradeFor(marks));
        assertEquals(point, scale.pointFor(marks), 0.0001);
    }

    // TC-MK-01 : invalid marks (just outside the 0..100 range)
    @ParameterizedTest
    @ValueSource(doubles = {-1, -0.01, 100.01, 101})
    void invalidMarksAreRejected(double marks) {
        assertThrows(IllegalArgumentException.class, () -> scale.gradeFor(marks));
        assertThrows(IllegalArgumentException.class, () -> scale.pointFor(marks));
    }

    @Test
    void nanIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> scale.gradeFor(Double.NaN));
    }
}
