package com.unitrack.course;

import com.unitrack.dto.CourseRequest;
import com.unitrack.enrollment.EnrollmentRepository;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.ResultRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock CourseRepository courseRepository;
    @Mock ResultRepository resultRepository;
    @Mock EnrollmentRepository enrollmentRepository;
    @InjectMocks CourseService courseService;

    private static CourseRequest valid() {
        return new CourseRequest("cse101", "Intro to Programming", 3.0, 40);
    }

    // TC-CRS-01: add valid course
    @Test
    void addValidCourse() {
        when(courseRepository.existsByCourseCodeIgnoreCase("CSE101")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course saved = courseService.create(valid());

        assertEquals("CSE101", saved.getCourseCode());   // code is normalised to upper case
        assertEquals(3.0, saved.getCredit());
        verify(courseRepository).save(any(Course.class));
    }

    // TC-CRS-02: empty course name
    @Test
    void emptyCourseNameIsRejected() {
        CourseRequest req = new CourseRequest("CSE101", "  ", 3.0, 40);
        assertThrows(BusinessException.class, () -> courseService.create(req));
        verify(courseRepository, never()).save(any());
    }

    // TC-CRS-03: empty course code
    @Test
    void emptyCourseCodeIsRejected() {
        CourseRequest req = new CourseRequest("", "Name", 3.0, 40);
        assertThrows(BusinessException.class, () -> courseService.create(req));
        verify(courseRepository, never()).save(any());
    }

    // TC-CRS-04: duplicate course code
    @Test
    void duplicateCourseCodeIsRejected() {
        when(courseRepository.existsByCourseCodeIgnoreCase("CSE101")).thenReturn(true);
        BusinessException ex = assertThrows(BusinessException.class, () -> courseService.create(valid()));
        assertTrue(ex.getMessage().contains("already exists"));
        verify(courseRepository, never()).save(any());
    }

    // TC-CRS-05/06: zero and negative credit
    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -0.5})
    void nonPositiveCreditIsRejected(double credit) {
        CourseRequest req = new CourseRequest("CSE101", "Name", credit, 40);
        assertThrows(BusinessException.class, () -> courseService.create(req));
        verify(courseRepository, never()).save(any());
    }

    // TC-CRS-07/08: zero and negative capacity
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -40})
    void nonPositiveCapacityIsRejected(int capacity) {
        CourseRequest req = new CourseRequest("CSE101", "Name", 3.0, capacity);
        assertThrows(BusinessException.class, () -> courseService.create(req));
        verify(courseRepository, never()).save(any());
    }

    // TC-CRS-09: update existing course
    @Test
    void updateExistingCourse() {
        Course existing = new Course("CSE101", "Old name", 3.0, 40);
        existing.setId(1L);
        when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(courseRepository.existsByCourseCodeIgnoreCaseAndIdNot("CSE101", 1L)).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        Course updated = courseService.update(1L, new CourseRequest("CSE101", "New name", 4.0, 50));

        assertEquals("New name", updated.getCourseName());
        assertEquals(4.0, updated.getCredit());
        assertEquals(50, updated.getCapacity());
    }

    // TC-CRS-10: update a course that does not exist
    @Test
    void updateMissingCourseIsNotFound() {
        when(courseRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> courseService.update(5L, valid()));
    }

    // TC-CRS-11: delete existing course
    @Test
    void deleteExistingCourse() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(resultRepository.existsByCourseId(1L)).thenReturn(false);
        when(enrollmentRepository.existsByCourse_Id(1L)).thenReturn(false);

        courseService.delete(1L);

        verify(courseRepository).deleteById(1L);
    }

    // TC-CRS-12: course with results cannot be deleted
    @Test
    void courseWithResultsCannotBeDeleted() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(resultRepository.existsByCourseId(1L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> courseService.delete(1L));
        verify(courseRepository, never()).deleteById(any());
    }

    // TC-CRS-13: course with enrolled students cannot be deleted
    @Test
    void courseWithEnrollmentsCannotBeDeleted() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        when(resultRepository.existsByCourseId(1L)).thenReturn(false);
        when(enrollmentRepository.existsByCourse_Id(1L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> courseService.delete(1L));
        verify(courseRepository, never()).deleteById(any());
    }
}
