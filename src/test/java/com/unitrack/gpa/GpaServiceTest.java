package com.unitrack.gpa;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.admin.StudentSummary;
import com.unitrack.course.Course;
import com.unitrack.course.CourseRepository;
import com.unitrack.dto.GpaResponse;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.Result;
import com.unitrack.result.ResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GpaServiceTest {

    @Mock ResultRepository resultRepository;
    @Mock CourseRepository courseRepository;
    @Mock StudentDataSource studentDataSource;
    @InjectMocks GpaService gpaService;

    private static Course course(long id, double credit) {
        Course c = new Course("C" + id, "Course " + id, credit, 40);
        c.setId(id);
        return c;
    }

    private static Result result(long courseId, double point) {
        Result r = new Result();
        r.setStudentId(1L);
        r.setCourseId(courseId);
        r.setGradePoint(point);
        return r;
    }

    @BeforeEach
    void studentExists() {
        lenient().when(studentDataSource.findById(1L))
                .thenReturn(Optional.of(new StudentSummary(1L, "S1", "Test", "t@x.com", "SE", "B1")));
    }

    // TC-GPA-07: GPA includes the failed course, CGPA ignores it
    @Test
    void gpaCountsAllResultsAndCgpaCountsOnlyPassed() {
        when(resultRepository.findByStudentId(1L)).thenReturn(List.of(result(10, 4.0), result(11, 0.0)));
        when(courseRepository.findAllById(any())).thenReturn(List.of(course(10, 3), course(11, 3)));

        GpaResponse gpa = gpaService.gpa(1L);
        GpaResponse cgpa = gpaService.cgpa(1L);

        assertEquals(2.0, gpa.value(), 0.0001);   // (4*3 + 0*3) / 6
        assertEquals(4.0, cgpa.value(), 0.0001);  // only passed course
        assertEquals(1, cgpa.courseCount());
    }

    // TC-GPA-08: student without results
    @Test
    void noResultsGivesZero() {
        when(resultRepository.findByStudentId(1L)).thenReturn(List.of());
        when(courseRepository.findAllById(any())).thenReturn(List.of());
        assertEquals(0.0, gpaService.gpa(1L).value(), 0.0001);
    }

    // TC-GPA-09: unknown student
    @Test
    void unknownStudentIsNotFound() {
        when(studentDataSource.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> gpaService.gpa(99L));
    }
}
