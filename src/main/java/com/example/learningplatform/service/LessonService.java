package com.example.learningplatform.service;

import com.example.learningplatform.domain.Lesson;
import com.example.learningplatform.domain.LessonMaterial;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.api.model.LessonCreateRequest;
import com.example.learningplatform.api.model.LessonMaterialRequest;
import com.example.learningplatform.api.model.LessonMaterialResponse;
import com.example.learningplatform.api.model.LessonResponse;
import com.example.learningplatform.api.model.LessonUpdateRequest;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.LessonMaterialRepository;
import com.example.learningplatform.repository.LessonRepository;
import com.example.learningplatform.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    private final LessonMaterialRepository lessonMaterialRepository;
    private final DtoMapper mapper;

    @Transactional
    public LessonResponse create(Long moduleId, LessonCreateRequest request) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module with id " + moduleId + " not found"));
        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        lesson.setOrderIndex(request.orderIndex());
        module.getLessons().add(lesson);
        return mapper.toLessonResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public LessonResponse update(Long id, LessonUpdateRequest request) {
        Lesson lesson = getLesson(id);
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        lesson.setOrderIndex(request.orderIndex());
        return mapper.toLessonResponse(lesson);
    }

    @Transactional(readOnly = true)
    public LessonResponse findById(Long id) {
        return mapper.toLessonResponse(getLesson(id));
    }

    @Transactional(readOnly = true)
    public List<LessonResponse> findByModule(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId).stream()
                .map(mapper::toLessonResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        lessonRepository.delete(getLesson(id));
    }

    @Transactional
    public LessonMaterialResponse addMaterial(Long lessonId, LessonMaterialRequest request) {
        Lesson lesson = getLesson(lessonId);
        LessonMaterial material = new LessonMaterial();
        material.setLesson(lesson);
        material.setTitle(request.title());
        material.setUrl(request.url());
        material.setDescription(request.description());
        lesson.getMaterials().add(material);
        return mapper.toLessonMaterialResponse(lessonMaterialRepository.save(material));
    }

    @Transactional(readOnly = true)
    public List<LessonMaterialResponse> findMaterials(Long lessonId) {
        return lessonMaterialRepository.findByLessonId(lessonId).stream()
                .map(mapper::toLessonMaterialResponse)
                .toList();
    }

    @Transactional
    public void deleteMaterial(Long materialId) {
        LessonMaterial material = lessonMaterialRepository.findById(materialId)
                .orElseThrow(() -> new NotFoundException("Lesson material with id " + materialId + " not found"));
        lessonMaterialRepository.delete(material);
    }

    private Lesson getLesson(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Lesson with id " + id + " not found"));
    }
}
