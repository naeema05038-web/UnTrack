package com.unitrack.dto;

public class StudentResponse {
    private Long id;
    private String studentId;
    private String name;
    private String email;
    private String department;
    private String batch;

    public StudentResponse(Long id, String studentId, String name, String email, String department, String batch) {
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
