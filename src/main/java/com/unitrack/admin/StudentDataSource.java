package com.unitrack.admin;

import java.util.List;
import java.util.Optional;

/**
 * The ONLY place where the Admin module reads student/enrollment data.
 * Implementation: RepositoryStudentDataSource (uses Member 1's StudentRepository and EnrollmentRepository).
 */
public interface StudentDataSource {
    List<StudentSummary> findAll();

    Optional<StudentSummary> findById(Long id);

    long countEnrollments();
}
