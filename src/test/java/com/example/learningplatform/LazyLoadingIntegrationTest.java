package com.example.learningplatform;

import com.example.learningplatform.domain.Category;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.repository.CategoryRepository;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.UserRepository;
import com.example.learningplatform.service.LazyLoadingService;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LazyLoadingIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LazyLoadingService lazyLoadingService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private Long courseId;

    @BeforeEach
    void createCourse() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        courseId = template.execute(status -> {
            Category category = new Category();
            category.setName("Programming");
            categoryRepository.save(category);

            User teacher = new User();
            teacher.setName("Teacher");
            teacher.setEmail("lazy-teacher@test.local");
            teacher.setPasswordHash("hash");
            teacher.setRole(Role.TEACHER);
            userRepository.save(teacher);

            Course course = new Course();
            course.setTitle("Lazy course");
            course.setCategory(category);
            course.setTeacher(teacher);

            Module first = new Module();
            first.setCourse(course);
            first.setTitle("First module");
            first.setOrderIndex(1);
            course.getModules().add(first);

            Module second = new Module();
            second.setCourse(course);
            second.setTitle("Second module");
            second.setOrderIndex(2);
            course.getModules().add(second);

            return courseRepository.saveAndFlush(course).getId();
        });
    }

    @Test
    void loadsLazyCollectionInsideTransaction() {
        assertThat(lazyLoadingService.moduleTitlesInsideTransaction(courseId))
                .containsExactlyInAnyOrder("First module", "Second module");
    }

    @Test
    void throwsLazyInitializationExceptionOutsideTransaction() {
        assertThatThrownBy(() -> lazyLoadingService.moduleTitlesOutsideTransaction(courseId))
                .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void loadsLazyCollectionWithEntityGraph() {
        assertThat(lazyLoadingService.moduleTitlesWithEntityGraph(courseId))
                .containsExactlyInAnyOrder("First module", "Second module");
    }
}
