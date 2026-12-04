package com.unitrack.dto;

/** type is "GPA" or "CGPA". */
public record GpaResponse(Long studentId, String type, double value, double totalCredits, int courseCount) {
}
