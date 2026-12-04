package com.unitrack.enrollment;

import com.unitrack.course.Course;
import com.unitrack.course.CourseRepository;
import com.unitrack.student.Student;
import com.unitrack.student.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private StudentRepository studentRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void testEnroll_Success() {
        Student student = new Student(); student.setId(1L);
        Course course = new Course("CSE101", "Java", 5);
        course.setId(1L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentAndCourse(student, course)).thenReturn(Optional.empty());

        enrollmentService.enrollStudent(1L, 1L);

        assertEquals(1, course.getEnrolledCount());
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void testEnroll_Duplicate_ThrowsException() {
        Student student = new Student(); student.setId(1L);
        Course course = new Course("CSE101", "Java", 5); course.setId(1L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentAndCourse(student, course)).thenReturn(Optional.of(new Enrollment()));

        Exception e = assertThrows(RuntimeException.class, () -> enrollmentService.enrollStudent(1L, 1L));
        assertTrue(e.getMessage().contains("already enrolled"));
    }
}
