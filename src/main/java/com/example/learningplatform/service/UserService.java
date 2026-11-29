package com.example.learningplatform.service;

import com.example.learningplatform.domain.Profile;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.ProfileRequest;
import com.example.learningplatform.api.model.ProfileResponse;
import com.example.learningplatform.api.model.RegisterRequest;
import com.example.learningplatform.api.model.UserCreateRequest;
import com.example.learningplatform.api.model.UserResponse;
import com.example.learningplatform.api.model.UserUpdateRequest;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DtoMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User with email " + request.email() + " already exists");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setPhone(request.phone());
        return mapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        return create(new UserCreateRequest(
                request.name(),
                request.email(),
                request.password(),
                Role.STUDENT,
                request.phone()
        ));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(mapper::toUserResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return mapper.toUserResponse(getUser(id));
    }

    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        return mapper.toUserResponse(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User with email " + email + " not found")));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getUser(id);
        if (!user.getEmail().equalsIgnoreCase(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User with email " + request.email() + " already exists");
        }
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        if (request.role() != null) {
            user.setRole(request.role());
        }
        return mapper.toUserResponse(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = getUser(id);
        if (!user.getCoursesTaught().isEmpty()) {
            throw new ConflictException("Cannot delete a teacher who has courses");
        }
        userRepository.delete(user);
    }

    @Transactional
    public ProfileResponse upsertProfile(Long userId, ProfileRequest request) {
        User user = getUser(userId);
        Profile profile = user.getProfile();
        if (profile == null) {
            profile = new Profile();
            profile.setUser(user);
            user.setProfile(profile);
        }
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());
        profile.setLocation(request.location());
        profile.setPhone(request.phone());
        profile.setBirthDate(request.birthDate());
        userRepository.save(user);
        return mapper.toProfileResponse(profile);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long userId) {
        User user = getUser(userId);
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new NotFoundException("Profile for user " + userId + " not found");
        }
        return mapper.toProfileResponse(profile);
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }
}
