package com.unitrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CourseRequest {

    @NotBlank(message = "Course code is required")
    @Size(max = 30, message = "Course code must be at most 30 characters")
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(max = 100, message = "Course name must be at most 100 characters")
    private String courseName;

    @NotNull(message = "Credit is required")
    @Positive(message = "Credit must be greater than zero")
    private Double credit;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than zero")
    private Integer capacity;

    public CourseRequest() {
    }

    public CourseRequest(String courseCode, String courseName, Double credit, Integer capacity) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credit = credit;
        this.capacity = capacity;
    }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public Double getCredit() { return credit; }
    public void setCredit(Double credit) { this.credit = credit; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
