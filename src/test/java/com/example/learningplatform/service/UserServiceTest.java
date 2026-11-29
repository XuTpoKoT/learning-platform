package com.example.learningplatform.service;

import com.example.learningplatform.api.model.UserCreateRequest;
import com.example.learningplatform.api.model.UserResponse;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DtoMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createsUserWithEncodedPassword() {
        UserCreateRequest request = new UserCreateRequest(
                "Новый студент",
                "new@test.local",
                "secret123",
                Role.STUDENT,
                "+7 900 000-00-00"
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });
        when(mapper.toUserResponse(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getPhone(),
                    user.getCreatedAt(),
                    null
            );
        });

        UserResponse response = userService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.email()).isEqualTo("new@test.local");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("encoded");
        verify(passwordEncoder).encode("secret123");
    }

    @Test
    void rejectsDuplicateEmail() {
        UserCreateRequest request = new UserCreateRequest(
                "Дубликат",
                "duplicate@test.local",
                "secret123",
                Role.STUDENT,
                null
        );
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registersNewUserAsStudent() {
        when(userRepository.existsByEmail("register@test.local")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(11L);
            return user;
        });
        when(mapper.toUserResponse(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getPhone(),
                    user.getCreatedAt(),
                    null
            );
        });

        UserResponse response = userService.register(new com.example.learningplatform.api.model.RegisterRequest(
                "Регистрация",
                "register@test.local",
                "secret123",
                null
        ));

        assertThat(response.role()).isEqualTo(Role.STUDENT);
    }
}
