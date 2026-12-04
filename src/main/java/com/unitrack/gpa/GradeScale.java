package com.unitrack.gpa;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Marks -> grade / grade point conversion. Kept in ONE place so it is easy to change.
 *
 * !!! PLACEHOLDER SCALE !!!
 * This is a commonly used 4.00 scale and is NOT confirmed as our university's official table.
 * Replace the values in defaultBands() with the official table before final submission.
 */
@Component
public class GradeScale {

    public record Band(double minMarks, String grade, double point) {
    }

    private final List<Band> bands = defaultBands();

    /** Highest band first. A mark belongs to the first band where marks >= minMarks. */
    private static List<Band> defaultBands() {
        return List.of(
                new Band(80, "A+", 4.00),
                new Band(75, "A", 3.75),
                new Band(70, "A-", 3.50),
                new Band(65, "B+", 3.25),
                new Band(60, "B", 3.00),
                new Band(55, "B-", 2.75),
                new Band(50, "C+", 2.50),
                new Band(45, "C", 2.25),
                new Band(40, "D", 2.00),
                new Band(0, "F", 0.00));
    }

    public String gradeFor(double marks) {
        return bandFor(marks).grade();
    }

    public double pointFor(double marks) {
        return bandFor(marks).point();
    }

    private Band bandFor(double marks) {
        if (Double.isNaN(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        for (Band b : bands) {
            if (marks >= b.minMarks()) {
                return b;
            }
        }
        throw new IllegalStateException("No grade band found");
    }
}
