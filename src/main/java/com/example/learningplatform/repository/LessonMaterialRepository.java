package com.example.learningplatform.repository;

import com.example.learningplatform.domain.LessonMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonMaterialRepository extends JpaRepository<LessonMaterial, Long> {

    List<LessonMaterial> findByLessonId(Long lessonId);
}
