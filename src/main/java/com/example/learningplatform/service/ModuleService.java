package com.example.learningplatform.service;

import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.api.model.ModuleCreateRequest;
import com.example.learningplatform.api.model.ModuleResponse;
import com.example.learningplatform.api.model.ModuleUpdateRequest;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final DtoMapper mapper;

    @Transactional
    public ModuleResponse create(Long courseId, ModuleCreateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        Module module = new Module();
        module.setCourse(course);
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());
        course.getModules().add(module);
        return mapper.toModuleResponse(moduleRepository.save(module));
    }

    @Transactional
    public ModuleResponse update(Long id, ModuleUpdateRequest request) {
        Module module = getModule(id);
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());
        return mapper.toModuleResponse(module);
    }

    @Transactional(readOnly = true)
    public ModuleResponse findById(Long id) {
        return mapper.toModuleResponse(getModule(id));
    }

    @Transactional(readOnly = true)
    public List<ModuleResponse> findByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(mapper::toModuleResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        moduleRepository.delete(getModule(id));
    }

    private Module getModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Module with id " + id + " not found"));
    }
}
