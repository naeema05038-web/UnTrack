package com.unitrack.course;

import com.unitrack.dto.CourseRequest;
import com.unitrack.enrollment.EnrollmentRepository;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.ResultRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final ResultRepository resultRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository, ResultRepository resultRepository,
                         EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.resultRepository = resultRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public Course create(CourseRequest req) {
        validate(req);
        String code = req.getCourseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new BusinessException("Course code already exists: " + code, HttpStatus.CONFLICT);
        }
        Course course = new Course(code, req.getCourseName().trim(), req.getCredit(), req.getCapacity());
        return courseRepository.save(course);
    }

    public Course update(Long id, CourseRequest req) {
        validate(req);
        Course course = getById(id);
        String code = req.getCourseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id)) {
            throw new BusinessException("Course code already exists: " + code, HttpStatus.CONFLICT);
        }
        course.setCourseCode(code);
        course.setCourseName(req.getCourseName().trim());
        course.setCredit(req.getCredit());
        course.setCapacity(req.getCapacity());
        return courseRepository.save(course);
    }

    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new BusinessException("Course not found", HttpStatus.NOT_FOUND);
        }
        if (resultRepository.existsByCourseId(id)) {
            throw new BusinessException("Cannot delete: results already exist for this course", HttpStatus.CONFLICT);
        }
        if (enrollmentRepository.existsByCourse_Id(id)) {
            throw new BusinessException("Cannot delete: students are enrolled in this course", HttpStatus.CONFLICT);
        }
        courseRepository.deleteById(id);
    }

    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Course not found", HttpStatus.NOT_FOUND));
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public List<Course> search(String q) {
        if (q == null || q.isBlank()) {
            return findAll();
        }
        String term = q.trim();
        return courseRepository.findByCourseCodeContainingIgnoreCaseOrCourseNameContainingIgnoreCase(term, term);
    }

    public long count() {
        return courseRepository.count();
    }

    public List<Course> recent() {
        return courseRepository.findTop5ByOrderByIdDesc();
    }

    /** Business validation (also protects us when the service is called without the web layer). */
    private void validate(CourseRequest req) {
        if (req == null || req.getCourseCode() == null || req.getCourseCode().isBlank()) {
            throw new BusinessException("Course code is required", HttpStatus.BAD_REQUEST);
        }
        if (req.getCourseName() == null || req.getCourseName().isBlank()) {
            throw new BusinessException("Course name is required", HttpStatus.BAD_REQUEST);
        }
        if (req.getCredit() == null || req.getCredit() <= 0) {
            throw new BusinessException("Credit must be greater than zero", HttpStatus.BAD_REQUEST);
        }
        if (req.getCapacity() == null || req.getCapacity() <= 0) {
            throw new BusinessException("Capacity must be greater than zero", HttpStatus.BAD_REQUEST);
        }
    }
}
