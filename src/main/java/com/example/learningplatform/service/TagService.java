package com.example.learningplatform.service;

import com.example.learningplatform.domain.Tag;
import com.example.learningplatform.api.model.TagRequest;
import com.example.learningplatform.api.model.TagResponse;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final DtoMapper mapper;

    @Transactional
    public TagResponse create(TagRequest request) {
        if (tagRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Tag " + request.name() + " already exists");
        }
        Tag tag = new Tag();
        tag.setName(request.name().trim());
        return mapper.toTagResponse(tagRepository.save(tag));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> findAll() {
        return tagRepository.findAll().stream()
                .map(mapper::toTagResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagResponse findById(Long id) {
        return mapper.toTagResponse(getTag(id));
    }

    @Transactional
    public TagResponse update(Long id, TagRequest request) {
        Tag tag = getTag(id);
        if (!tag.getName().equalsIgnoreCase(request.name())
                && tagRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Tag " + request.name() + " already exists");
        }
        tag.setName(request.name().trim());
        return mapper.toTagResponse(tag);
    }

    @Transactional
    public void delete(Long id) {
        tagRepository.delete(getTag(id));
    }

    @Transactional
    public Set<Tag> resolveTags(Set<String> names) {
        Set<Tag> tags = new LinkedHashSet<>();
        if (names == null) {
            return tags;
        }
        names.stream()
                .filter(name -> name != null && !name.isBlank())
                .map(String::trim)
                .forEach(name -> tags.add(tagRepository.findByNameIgnoreCase(name)
                        .orElseGet(() -> {
                            Tag tag = new Tag();
                            tag.setName(name);
                            return tagRepository.save(tag);
                        })));
        return tags;
    }

    private Tag getTag(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tag with id " + id + " not found"));
    }
}
