package com.unitrack.course;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByCourseCodeIgnoreCase(String courseCode);

    boolean existsByCourseCodeIgnoreCaseAndIdNot(String courseCode, Long id);

    List<Course> findByCourseCodeContainingIgnoreCaseOrCourseNameContainingIgnoreCase(String code, String name);

    List<Course> findTop5ByOrderByIdDesc();
}
