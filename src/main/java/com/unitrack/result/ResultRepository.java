package com.unitrack.result;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    boolean existsByCourseId(Long courseId);

    List<Result> findByStudentId(Long studentId);

    List<Result> findTop5ByOrderByIdDesc();
}
