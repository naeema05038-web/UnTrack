package com.unitrack.gpa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Pure calculation (no database): credit-weighted GPA = sum(gradePoint x credit) / sum(credit). */
public final class GpaCalculator {

    public record CourseScore(double gradePoint, double credit) {
    }

    private GpaCalculator() {
    }

    public static double calculate(List<CourseScore> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0.0;
        }
        double weighted = 0;
        double credits = 0;
        for (CourseScore s : scores) {
            if (s.gradePoint() < 0 || s.credit() < 0) {
                throw new IllegalArgumentException("Grade point and credit cannot be negative");
            }
            weighted += s.gradePoint() * s.credit();
            credits += s.credit();
        }
        if (credits == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(weighted / credits).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double totalCredits(List<CourseScore> scores) {
        return scores.stream().mapToDouble(CourseScore::credit).sum();
    }
}
