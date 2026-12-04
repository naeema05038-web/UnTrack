package com.unitrack.result;

import jakarta.persistence.*;

@Entity
@Table(name = "results",
        uniqueConstraints = @UniqueConstraint(name = "uk_result_student_course", columnNames = {"student_id", "course_id"}))
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numeric reference to students.id (Member 1's table). No Student entity here on purpose. */
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "marks", nullable = false)
    private Double marks;

    @Column(name = "grade", nullable = false, length = 5)
    private String grade;

    @Column(name = "grade_point", nullable = false)
    private Double gradePoint;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public Double getGradePoint() { return gradePoint; }
    public void setGradePoint(Double gradePoint) { this.gradePoint = gradePoint; }
}
