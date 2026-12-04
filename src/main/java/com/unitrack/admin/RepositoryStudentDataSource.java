package com.unitrack.admin;

import com.unitrack.enrollment.EnrollmentRepository;
import com.unitrack.student.Student;
import com.unitrack.student.StudentRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Real student/enrollment data from Member 1's tables (replaces the old temporary sample data). */
@Component
public class RepositoryStudentDataSource implements StudentDataSource {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public RepositoryStudentDataSource(StudentRepository studentRepository, EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<StudentSummary> findAll() {
        return studentRepository.findAll().stream().map(this::toSummary).toList();
    }

    @Override
    public Optional<StudentSummary> findById(Long id) {
        return studentRepository.findById(id).map(this::toSummary);
    }

    @Override
    public long countEnrollments() {
        return enrollmentRepository.count();
    }

    private StudentSummary toSummary(Student s) {
        return new StudentSummary(s.getId(), s.getStudentId(), s.getName(), s.getEmail(), s.getDepartment(), s.getBatch());
    }
}
