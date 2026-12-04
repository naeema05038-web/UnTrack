package com.unitrack.result;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.admin.StudentSummary;
import com.unitrack.course.Course;
import com.unitrack.course.CourseRepository;
import com.unitrack.dto.ResultRequest;
import com.unitrack.exception.BusinessException;
import com.unitrack.gpa.GradeScale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final CourseRepository courseRepository;
    private final StudentDataSource studentDataSource;
    private final GradeScale gradeScale;

    public ResultService(ResultRepository resultRepository, CourseRepository courseRepository,
                         StudentDataSource studentDataSource, GradeScale gradeScale) {
        this.resultRepository = resultRepository;
        this.courseRepository = courseRepository;
        this.studentDataSource = studentDataSource;
        this.gradeScale = gradeScale;
    }

    public Result create(ResultRequest req) {
        validateMarks(req.getMarks());
        if (req.getStudentId() == null) {
            throw new BusinessException("Student is required", HttpStatus.BAD_REQUEST);
        }
        if (req.getCourseId() == null) {
            throw new BusinessException("Course is required", HttpStatus.BAD_REQUEST);
        }
        studentDataSource.findById(req.getStudentId())
                .orElseThrow(() -> new BusinessException("Student not found", HttpStatus.NOT_FOUND));
        if (!courseRepository.existsById(req.getCourseId())) {
            throw new BusinessException("Course not found", HttpStatus.NOT_FOUND);
        }
        if (resultRepository.existsByStudentIdAndCourseId(req.getStudentId(), req.getCourseId())) {
            throw new BusinessException("A result already exists for this student and course", HttpStatus.CONFLICT);
        }
        Result result = new Result();
        result.setStudentId(req.getStudentId());
        result.setCourseId(req.getCourseId());
        applyMarks(result, req.getMarks());
        return resultRepository.save(result);
    }

    public Result updateMarks(Long id, Double marks) {
        validateMarks(marks);
        Result result = getById(id);
        applyMarks(result, marks);
        return resultRepository.save(result);
    }

    public Result getById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Result not found", HttpStatus.NOT_FOUND));
    }

    public List<Result> findByStudent(Long studentId) {
        return resultRepository.findByStudentId(studentId);
    }

    public long count() {
        return resultRepository.count();
    }

    public List<ResultRow> allRows() {
        return toRows(resultRepository.findAll());
    }

    public List<ResultRow> recentRows() {
        return toRows(resultRepository.findTop5ByOrderByIdDesc());
    }

    public List<ResultRow> rowsForStudent(Long studentId) {
        return toRows(resultRepository.findByStudentId(studentId));
    }

    /** Marks must be a number from 0 to 100 (both included). */
    void validateMarks(Double marks) {
        if (marks == null || marks.isNaN()) {
            throw new BusinessException("Marks are required", HttpStatus.BAD_REQUEST);
        }
        if (marks < 0 || marks > 100) {
            throw new BusinessException("Marks must be between 0 and 100", HttpStatus.BAD_REQUEST);
        }
    }

    private void applyMarks(Result result, double marks) {
        result.setMarks(marks);
        result.setGrade(gradeScale.gradeFor(marks));
        result.setGradePoint(gradeScale.pointFor(marks));
    }

    private List<ResultRow> toRows(List<Result> results) {
        Set<Long> courseIds = new HashSet<>();
        results.forEach(r -> courseIds.add(r.getCourseId()));
        Map<Long, Course> courses = courseRepository.findAllById(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, Function.identity()));
        Map<Long, StudentSummary> students = studentDataSource.findAll().stream()
                .collect(Collectors.toMap(StudentSummary::getId, Function.identity()));

        return results.stream().map(r -> {
            Course c = courses.get(r.getCourseId());
            StudentSummary s = students.get(r.getStudentId());
            return new ResultRow(r.getId(),
                    s == null ? "-" : s.getStudentId(),
                    s == null ? "Unknown student" : s.getName(),
                    c == null ? "-" : c.getCourseCode(),
                    c == null ? "Unknown course" : c.getCourseName(),
                    c == null ? null : c.getCredit(),
                    r.getMarks(), r.getGrade(), r.getGradePoint());
        }).toList();
    }
}
