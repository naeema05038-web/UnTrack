package com.unitrack.course;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 30)
    private String courseCode;

    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    @Column(name = "credit", nullable = false)
    private Double credit;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    /** Seats taken. Kept from Member 1's student module (used by EnrollmentService and the student course page). */
    @Column(name = "enrolled_count", nullable = false)
    private int enrolledCount = 0;

    public Course() {
    }

    public Course(String courseCode, String courseName, Double credit, Integer capacity) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credit = credit;
        this.capacity = capacity;
    }

    /** Constructor used by Member 1's enrollment tests (no credit). */
    public Course(String courseCode, String courseName, int capacity) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.capacity = capacity;
    }

    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public Double getCredit() { return credit; }
    public void setCredit(Double credit) { this.credit = credit; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}
