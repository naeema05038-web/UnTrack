package com.unitrack.result;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.admin.StudentSummary;
import com.unitrack.course.CourseRepository;
import com.unitrack.dto.ResultRequest;
import com.unitrack.exception.BusinessException;
import com.unitrack.gpa.GradeScale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock ResultRepository resultRepository;
    @Mock CourseRepository courseRepository;
    @Mock StudentDataSource studentDataSource;

    private ResultService service;

    @BeforeEach
    void setUp() {
        service = new ResultService(resultRepository, courseRepository, studentDataSource, new GradeScale());
    }

    @AfterEach
    void tearDown() {
        service = null;
    }

    private void studentAndCourseExist() {
        when(studentDataSource.findById(1L))
                .thenReturn(Optional.of(new StudentSummary(1L, "S1", "Test", "t@x.com", "SE", "B1")));
        when(courseRepository.existsById(2L)).thenReturn(true);
        when(resultRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(resultRepository.save(any(Result.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // TC-MK-01..04: Boundary Value Analysis - valid marks 0, 1, 99, 100
    @ParameterizedTest(name = "valid marks {0}")
    @CsvSource({"0", "1", "99", "100"})
    void validBoundaryMarksAreSaved(double marks) {
        studentAndCourseExist();
        Result saved = service.create(new ResultRequest(1L, 2L, marks));
        assertEquals(marks, saved.getMarks());
        assertNotNull(saved.getGrade());
        verify(resultRepository).save(any(Result.class));
    }

    // TC-MK-05..06: BVA - invalid marks -1 and 101 (and just-outside values)
    @ParameterizedTest(name = "invalid marks {0}")
    @ValueSource(doubles = {-1, -0.01, 100.01, 101})
    void invalidMarksAreRejected(double marks) {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.create(new ResultRequest(1L, 2L, marks)));
        assertTrue(ex.getMessage().contains("between 0 and 100"));
        verify(resultRepository, never()).save(any());
    }

    // TC-RES-07: missing marks
    @Test
    void missingMarksAreRejected() {
        assertThrows(BusinessException.class, () -> service.create(new ResultRequest(1L, 2L, null)));
    }

    // TC-RES-08: duplicate result for the same student and course
    @Test
    void duplicateResultIsRejected() {
        when(studentDataSource.findById(1L))
                .thenReturn(Optional.of(new StudentSummary(1L, "S1", "Test", "t@x.com", "SE", "B1")));
        when(courseRepository.existsById(2L)).thenReturn(true);
        when(resultRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.create(new ResultRequest(1L, 2L, 75.0)));
        verify(resultRepository, never()).save(any());
    }

    // TC-RES-09: unknown student
    @Test
    void unknownStudentIsRejected() {
        when(studentDataSource.findById(9L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.create(new ResultRequest(9L, 2L, 75.0)));
    }

    // TC-RES-10: unknown course
    @Test
    void unknownCourseIsRejected() {
        when(studentDataSource.findById(1L))
                .thenReturn(Optional.of(new StudentSummary(1L, "S1", "Test", "t@x.com", "SE", "B1")));
        when(courseRepository.existsById(7L)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.create(new ResultRequest(1L, 7L, 75.0)));
    }

    // TC-RES-11: update marks recalculates grade and grade point
    @Test
    void updateMarksRecalculatesGrade() {
        Result existing = new Result();
        existing.setId(5L);
        existing.setMarks(30.0);
        existing.setGrade("F");
        existing.setGradePoint(0.0);
        when(resultRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(resultRepository.save(any(Result.class))).thenAnswer(inv -> inv.getArgument(0));

        Result updated = service.updateMarks(5L, 85.0);

        assertEquals(85.0, updated.getMarks());
        assertEquals("A+", updated.getGrade());
        assertEquals(4.0, updated.getGradePoint(), 0.0001);
    }

    // TC-RES-12: update a result that does not exist
    @Test
    void updateMissingResultIsNotFound() {
        when(resultRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.updateMarks(5L, 50.0));
    }
}
