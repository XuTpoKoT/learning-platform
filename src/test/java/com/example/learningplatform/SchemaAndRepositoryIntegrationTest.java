package com.example.learningplatform;

import com.example.learningplatform.domain.AnswerOption;
import com.example.learningplatform.domain.Assignment;
import com.example.learningplatform.domain.Category;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Lesson;
import com.example.learningplatform.domain.LessonMaterial;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.domain.Profile;
import com.example.learningplatform.domain.Question;
import com.example.learningplatform.domain.Quiz;
import com.example.learningplatform.domain.Tag;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.QuestionType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.repository.AssignmentRepository;
import com.example.learningplatform.repository.CategoryRepository;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.ModuleRepository;
import com.example.learningplatform.repository.ProfileRepository;
import com.example.learningplatform.repository.TagRepository;
import com.example.learningplatform.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaAndRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void flywayCreatesFullSchema() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class
        );

        assertThat(tables).contains(
                "users",
                "profiles",
                "categories",
                "tags",
                "courses",
                "course_tag",
                "enrollments",
                "modules",
                "lessons",
                "lesson_materials",
                "assignments",
                "submissions",
                "quizzes",
                "questions",
                "answer_options",
                "quiz_submissions",
                "quiz_answers",
                "course_reviews",
                "notifications",
                "flyway_schema_history"
        );
    }

    @Test
    @Transactional
    void savesCourseGraphAndLoadsLazyCollections() {
        Category category = category("Programming");
        User teacher = user("Teacher", "teacher@test.local", Role.TEACHER);
        Tag tag = tag("Java");

        Course course = new Course();
        course.setTitle("Hibernate course");
        course.setDescription("Lazy loading practice");
        course.setDuration("6 weeks");
        course.setStartDate(LocalDate.now());
        course.setCategory(category);
        course.setTeacher(teacher);
        course.setTags(new LinkedHashSet<>(Set.of(tag)));

        Module module = new Module();
        module.setCourse(course);
        module.setTitle("Module 1");
        module.setOrderIndex(1);
        course.getModules().add(module);

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle("Lesson 1");
        lesson.setOrderIndex(1);
        module.getLessons().add(lesson);

        LessonMaterial material = new LessonMaterial();
        material.setLesson(lesson);
        material.setTitle("Slides");
        material.setUrl("https://example.com/slides.pdf");
        lesson.getMaterials().add(material);

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle("Assignment 1");
        assignment.setMaxScore(100);
        lesson.getAssignments().add(assignment);

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle("Module quiz");
        module.getQuizzes().add(quiz);

        Question question = new Question();
        question.setQuiz(quiz);
        question.setText("What is JPA?");
        question.setType(QuestionType.SINGLE_CHOICE);
        question.setPoints(10);
        question.setOrderIndex(1);
        quiz.getQuestions().add(question);

        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText("Specification");
        option.setCorrect(true);
        option.setOrderIndex(1);
        question.getOptions().add(option);

        Course saved = courseRepository.saveAndFlush(course);
        Long courseId = saved.getId();
        entityManager.clear();

        Course loaded = courseRepository.findById(courseId).orElseThrow();

        assertThat(loaded.getModules()).extracting(Module::getTitle).containsExactly("Module 1");
        assertThat(loaded.getTags()).extracting(Tag::getName).containsExactly("Java");
        assertThat(loaded.getModules().getFirst().getLessons())
                .extracting(Lesson::getTitle)
                .containsExactly("Lesson 1");
        assertThat(loaded.getModules().getFirst().getLessons().getFirst().getMaterials()).hasSize(1);
        assertThat(loaded.getModules().getFirst().getLessons().getFirst().getAssignments()).hasSize(1);
        assertThat(loaded.getModules().getFirst().getQuizzes()).hasSize(1);
        assertThat(loaded.getModules().getFirst().getQuizzes().getFirst().getQuestions()).hasSize(1);
        assertThat(loaded.getModules().getFirst().getQuizzes().getFirst().getQuestions().getFirst().getOptions())
                .hasSize(1);
    }

    @Test
    @Transactional
    void updatesAndDeletesCourseWithDependentObjects() {
        Category category = category("Programming");
        User teacher = user("Teacher", "teacher@test.local", Role.TEACHER);

        Course course = new Course();
        course.setTitle("Old title");
        course.setCategory(category);
        course.setTeacher(teacher);

        Module module = new Module();
        module.setCourse(course);
        module.setTitle("Module");
        module.setOrderIndex(1);
        course.getModules().add(module);

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle("Lesson");
        module.getLessons().add(lesson);

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle("Assignment");
        assignment.setMaxScore(50);
        lesson.getAssignments().add(assignment);

        Course saved = courseRepository.saveAndFlush(course);
        Long courseId = saved.getId();
        Long moduleId = module.getId();
        Long assignmentId = assignment.getId();
        entityManager.clear();

        Course toUpdate = courseRepository.findById(courseId).orElseThrow();
        toUpdate.setTitle("New title");
        courseRepository.saveAndFlush(toUpdate);
        entityManager.clear();

        assertThat(courseRepository.findById(courseId).orElseThrow().getTitle()).isEqualTo("New title");

        Course toDelete = courseRepository.findById(courseId).orElseThrow();
        courseRepository.delete(toDelete);
        courseRepository.flush();
        entityManager.clear();

        assertThat(courseRepository.findById(courseId)).isEmpty();
        assertThat(moduleRepository.findById(moduleId)).isEmpty();
        assertThat(assignmentRepository.findById(assignmentId)).isEmpty();
    }

    @Test
    @Transactional
    void cascadesOneToOneProfile() {
        User user = new User();
        user.setName("Student");
        user.setEmail("profile@test.local");
        user.setPasswordHash("hash");
        user.setRole(Role.STUDENT);

        Profile profile = new Profile();
        profile.setUser(user);
        profile.setBio("Bio");
        profile.setLocation("Moscow");
        user.setProfile(profile);

        User saved = userRepository.saveAndFlush(user);
        Long userId = saved.getId();
        Long profileId = profile.getId();
        entityManager.clear();

        User loaded = userRepository.findById(userId).orElseThrow();
        assertThat(loaded.getProfile().getBio()).isEqualTo("Bio");
        assertThat(loaded.getProfile().getUser().getId()).isEqualTo(userId);

        userRepository.delete(loaded);
        userRepository.flush();
        entityManager.clear();

        assertThat(userRepository.findById(userId)).isEmpty();
        assertThat(profileRepository.findById(profileId)).isEmpty();
    }

    @Test
    @Transactional
    void supportsManyToManyTagsAndRepositoryQueries() {
        Category category = category("Programming");
        User teacher = user("Teacher", "teacher@test.local", Role.TEACHER);
        Tag java = tag("Java");
        Tag spring = tag("Spring");

        Course course = new Course();
        course.setTitle("Spring Boot");
        course.setCategory(category);
        course.setTeacher(teacher);
        course.setTags(new LinkedHashSet<>(Set.of(java, spring)));
        courseRepository.saveAndFlush(course);
        entityManager.clear();

        assertThat(courseRepository.findByCategoryId(category.getId())).hasSize(1);
        assertThat(courseRepository.findByTeacherId(teacher.getId())).hasSize(1);
        assertThat(courseRepository.countByCategoryId(category.getId())).isEqualTo(1);
        assertThat(tagRepository.findByNameIgnoreCase("java")).isPresent();
    }

    private Category category(String name) {
        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }

    private User user(String name, String email, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash("hash");
        user.setRole(role);
        return userRepository.save(user);
    }

    private Tag tag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tagRepository.save(tag);
    }
}
