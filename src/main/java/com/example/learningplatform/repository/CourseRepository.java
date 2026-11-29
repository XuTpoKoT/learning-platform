package com.example.learningplatform.repository;

import com.example.learningplatform.domain.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {

    @EntityGraph(attributePaths = {"category", "teacher", "tags", "modules"})
    Optional<Course> findWithModulesAndTagsById(Long id);

    List<Course> findByCategoryId(Long categoryId);

    List<Course> findByTeacherId(Long teacherId);

    boolean existsByCategoryId(Long categoryId);

    long countByCategoryId(Long categoryId);
}
