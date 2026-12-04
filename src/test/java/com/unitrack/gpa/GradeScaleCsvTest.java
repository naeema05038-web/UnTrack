package com.unitrack.gpa;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Data-driven test: the marks and expected grades are read from a CSV file
 * (src/test/resources/grade-scale-test-data.csv). To test a new row, add a line to the CSV; no Java change needed.
 * The values follow the standard 4.00 scale in GradeScale.java.
 */
class GradeScaleCsvTest {

    private static GradeScale scale;
    private static int rowsChecked;

    // Runs ONCE before all tests in this class (so it must be static)
    @BeforeAll
    static void createScaleOnce() {
        scale = new GradeScale();
        rowsChecked = 0;
    }

    // Runs ONCE after all tests in this class
    @AfterAll
    static void printSummary() {
        System.out.println("GradeScaleCsvTest: " + rowsChecked + " CSV rows checked");
        scale = null;
    }

    // TC-CSV-01: every CSV row (band edges and values just below them)
    @ParameterizedTest(name = "marks {0} -> grade {1}, point {2}")
    @CsvFileSource(resources = "/grade-scale-test-data.csv", numLinesToSkip = 1)
    void gradeAndPointMatchCsv(double marks, String expectedGrade, double expectedPoint) {
        assertEquals(expectedGrade, scale.gradeFor(marks));
        assertEquals(expectedPoint, scale.pointFor(marks), 0.0001);
        rowsChecked++;
    }
}
