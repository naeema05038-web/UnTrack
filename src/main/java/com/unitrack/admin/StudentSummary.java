package com.unitrack.admin;

/** Read-only view of a student (owned by Member 1's students table). */
public class StudentSummary {
    private final Long id;
    private final String studentId;
    private final String name;
    private final String email;
    private final String department;
    private final String batch;

    public StudentSummary(Long id, String studentId, String name, String email, String department, String batch) {
        this.id = id;
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.batch = batch;
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getBatch() { return batch; }
}
