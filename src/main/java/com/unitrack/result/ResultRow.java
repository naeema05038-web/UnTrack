package com.unitrack.result;

/** Display row for tables: a Result joined with student and course names. */
public class ResultRow {
    private final Long id;
    private final String studentCode;
    private final String studentName;
    private final String courseCode;
    private final String courseName;
    private final Double credit;
    private final Double marks;
    private final String grade;
    private final Double gradePoint;

    public ResultRow(Long id, String studentCode, String studentName, String courseCode, String courseName,
                     Double credit, Double marks, String grade, Double gradePoint) {
        this.id = id;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.credit = credit;
        this.marks = marks;
        this.grade = grade;
        this.gradePoint = gradePoint;
    }

    public Long getId() { return id; }
    public String getStudentCode() { return studentCode; }
    public String getStudentName() { return studentName; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public Double getCredit() { return credit; }
    public Double getMarks() { return marks; }
    public String getGrade() { return grade; }
    public Double getGradePoint() { return gradePoint; }
}
