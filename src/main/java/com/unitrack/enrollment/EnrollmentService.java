package com.unitrack.enrollment;

import com.unitrack.course.Course;
import com.unitrack.course.CourseRepository;
import com.unitrack.student.Student;
import com.unitrack.student.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseRepository courseRepository, StudentRepository studentRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public void enrollStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // 1. Duplicate Enrollment Prevention
        if (enrollmentRepository.findByStudentAndCourse(student, course).isPresent()) {
            throw new RuntimeException("You are already enrolled in this course!");
        }

        // 2. Course Capacity Validation
        if (course.getEnrolledCount() >= course.getCapacity()) {
            throw new RuntimeException("Course is full! No seats available.");
        }

        // Update course count
        course.setEnrolledCount(course.getEnrolledCount() + 1);
        courseRepository.save(course);

        // Save enrollment
        enrollmentRepository.save(new Enrollment(student, course));
    }

    public List<Enrollment> getMyCourses(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return enrollmentRepository.findByStudent(student);
    }
}