package com.unitrack.gpa;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.course.Course;
import com.unitrack.course.CourseRepository;
import com.unitrack.dto.GpaResponse;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.Result;
import com.unitrack.result.ResultRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GpaService {

    private final ResultRepository resultRepository;
    private final CourseRepository courseRepository;
    private final StudentDataSource studentDataSource;

    public GpaService(ResultRepository resultRepository, CourseRepository courseRepository,
                      StudentDataSource studentDataSource) {
        this.resultRepository = resultRepository;
        this.courseRepository = courseRepository;
        this.studentDataSource = studentDataSource;
    }

    /** GPA: all recorded results of the student. */
    public GpaResponse gpa(Long studentId) {
        return compute(studentId, "GPA", false);
    }

    /** CGPA: only completed (passed, grade point > 0) courses. */
    public GpaResponse cgpa(Long studentId) {
        return compute(studentId, "CGPA", true);
    }

    private GpaResponse compute(Long studentId, String type, boolean completedOnly) {
        studentDataSource.findById(studentId)
                .orElseThrow(() -> new BusinessException("Student not found", HttpStatus.NOT_FOUND));

        List<Result> results = resultRepository.findByStudentId(studentId);
        Set<Long> courseIds = new HashSet<>();
        results.forEach(r -> courseIds.add(r.getCourseId()));
        Map<Long, Course> courses = courseRepository.findAllById(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, Function.identity()));

        List<GpaCalculator.CourseScore> scores = new ArrayList<>();
        for (Result r : results) {
            Course c = courses.get(r.getCourseId());
            if (c == null || r.getGradePoint() == null) {
                continue;
            }
            if (completedOnly && r.getGradePoint() <= 0) {
                continue;
            }
            scores.add(new GpaCalculator.CourseScore(r.getGradePoint(), c.getCredit()));
        }
        return new GpaResponse(studentId, type, GpaCalculator.calculate(scores),
                GpaCalculator.totalCredits(scores), scores.size());
    }
}
