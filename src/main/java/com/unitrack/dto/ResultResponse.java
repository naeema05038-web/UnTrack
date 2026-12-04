package com.unitrack.dto;

import com.unitrack.result.Result;

public record ResultResponse(Long id, Long studentId, Long courseId, Double marks, String grade, Double gradePoint) {
    public static ResultResponse from(Result r) {
        return new ResultResponse(r.getId(), r.getStudentId(), r.getCourseId(), r.getMarks(), r.getGrade(), r.getGradePoint());
    }
}
