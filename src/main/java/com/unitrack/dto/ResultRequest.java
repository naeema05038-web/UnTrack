package com.unitrack.dto;

import jakarta.validation.constraints.NotNull;

/** studentId and courseId are used when creating a result. On update only marks is used. */
public class ResultRequest {

    private Long studentId;
    private Long courseId;

    @NotNull(message = "Marks are required")
    private Double marks;

    public ResultRequest() {
    }

    public ResultRequest(Long studentId, Long courseId, Double marks) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.marks = marks;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
}
