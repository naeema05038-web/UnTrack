package com.unitrack.enrollment;

import com.unitrack.course.Course;
import com.unitrack.student.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentAndCourse(Student student, Course course);
    List<Enrollment> findByStudent(Student student);
    boolean existsByCourse_Id(Long courseId);   // added at merge: used by admin course delete check
}
