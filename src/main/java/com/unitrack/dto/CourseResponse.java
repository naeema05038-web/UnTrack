package com.unitrack.dto;

import com.unitrack.course.Course;

public record CourseResponse(Long id, String courseCode, String courseName, Double credit, Integer capacity) {
    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getId(), c.getCourseCode(), c.getCourseName(), c.getCredit(), c.getCapacity());
    }
}
