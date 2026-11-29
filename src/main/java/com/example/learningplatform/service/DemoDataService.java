package com.example.learningplatform.service;

import com.example.learningplatform.domain.AnswerOption;
import com.example.learningplatform.domain.Assignment;
import com.example.learningplatform.domain.Category;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.CourseReview;
import com.example.learningplatform.domain.Enrollment;
import com.example.learningplatform.domain.Lesson;
import com.example.learningplatform.domain.LessonMaterial;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.domain.Notification;
import com.example.learningplatform.domain.Profile;
import com.example.learningplatform.domain.Question;
import com.example.learningplatform.domain.Quiz;
import com.example.learningplatform.domain.Tag;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.EnrollmentStatus;
import com.example.learningplatform.domain.enums.NotificationType;
import com.example.learningplatform.domain.enums.QuestionType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.repository.CategoryRepository;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.CourseReviewRepository;
import com.example.learningplatform.repository.EnrollmentRepository;
import com.example.learningplatform.repository.NotificationRepository;
import com.example.learningplatform.repository.TagRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemoDataService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void seed() {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("Администратор", "admin@learning.local", "admin123", Role.ADMIN, null);
        User teacher = createUser("Иван Преподаватель", "teacher@learning.local", "teacher123", Role.TEACHER,
                "Java-разработчик и преподаватель Spring");
        User student = createUser("Анна Студентова", "student@learning.local", "student123", Role.STUDENT,
                "Изучаю Java и Spring Boot");
        User student2 = createUser("Пётр Студентов", "student2@learning.local", "student123", Role.STUDENT,
                "Backend-разработчик, изучаю Hibernate");

        Category programming = category("Программирование");
        Category design = category("Дизайн");
        Category marketing = category("Маркетинг");

        Tag java = tag("Java");
        Tag spring = tag("Spring");
        Tag hibernate = tag("Hibernate");
        Tag sql = tag("SQL");
        Tag beginner = tag("Beginner");

        Course course = new Course();
        course.setTitle("Spring Boot и Hibernate");
        course.setDescription("Практический курс по разработке backend-приложений на Spring Boot и Hibernate.");
        course.setDuration("8 недель");
        course.setStartDate(LocalDate.now().plusDays(7));
        course.setCategory(programming);
        course.setTeacher(teacher);
        course.setTags(new LinkedHashSet<>(Set.of(java, spring, hibernate, sql, beginner)));

        Module module1 = new Module();
        module1.setCourse(course);
        module1.setTitle("Введение в ORM");
        module1.setOrderIndex(1);
        module1.setDescription("Основы JPA, Hibernate и маппинга сущностей.");
        course.getModules().add(module1);

        Lesson lesson1 = new Lesson();
        lesson1.setModule(module1);
        lesson1.setTitle("Что такое JPA и Hibernate");
        lesson1.setContent("JPA — это спецификация Java Persistence API, а Hibernate — одна из её реализаций.");
        lesson1.setVideoUrl("https://example.com/video/jpa-intro");
        lesson1.setOrderIndex(1);
        module1.getLessons().add(lesson1);

        LessonMaterial material1 = new LessonMaterial();
        material1.setLesson(lesson1);
        material1.setTitle("Конспект лекции");
        material1.setUrl("https://example.com/materials/jpa-intro.pdf");
        material1.setDescription("Краткий конспект по JPA и Hibernate");
        lesson1.getMaterials().add(material1);

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson1);
        assignment.setTitle("Сущности предметной области");
        assignment.setDescription("Спроектируйте JPA-сущности для учебной платформы и настройте связи.");
        assignment.setDueDate(LocalDateTime.now().plusDays(14));
        assignment.setMaxScore(100);
        lesson1.getAssignments().add(assignment);

        Lesson lesson2 = new Lesson();
        lesson2.setModule(module1);
        lesson2.setTitle("Настройка Spring Boot проекта");
        lesson2.setContent("Подключение Spring Data JPA, PostgreSQL и Flyway.");
        lesson2.setVideoUrl("https://example.com/video/spring-boot-setup");
        lesson2.setOrderIndex(2);
        module1.getLessons().add(lesson2);

        Quiz moduleQuiz = new Quiz();
        moduleQuiz.setModule(module1);
        moduleQuiz.setTitle("Проверка по модулю 1");
        moduleQuiz.setTimeLimit(15);
        module1.getQuizzes().add(moduleQuiz);

        addQuestion(
                moduleQuiz,
                "Что такое JPA?",
                QuestionType.SINGLE_CHOICE,
                10,
                1,
                new String[]{"Спецификация Java для персистентности", "Библиотека для работы с HTTP", "СУБД", "Шаблонизатор"},
                0
        );
        addQuestion(
                moduleQuiz,
                "Выберите стратегии загрузки связей в JPA",
                QuestionType.MULTIPLE_CHOICE,
                20,
                2,
                new String[]{"LAZY", "EAGER", "PROXY", "CACHE"},
                0,
                1
        );

        Module module2 = new Module();
        module2.setCourse(course);
        module2.setTitle("Связи и загрузка");
        module2.setOrderIndex(2);
        module2.setDescription("Один-к-одному, один-ко-многим, многие-ко-многим и Lazy Loading.");
        course.getModules().add(module2);

        Lesson lesson3 = new Lesson();
        lesson3.setModule(module2);
        lesson3.setTitle("Ленивая загрузка коллекций");
        lesson3.setContent("По умолчанию коллекции загружаются лениво. Доступ вне транзакции приводит к LazyInitializationException.");
        lesson3.setOrderIndex(1);
        module2.getLessons().add(lesson3);

        Quiz finalQuiz = new Quiz();
        finalQuiz.setCourse(course);
        finalQuiz.setTitle("Финальный экзамен");
        finalQuiz.setTimeLimit(30);
        course.getQuizzes().add(finalQuiz);
        addQuestion(
                finalQuiz,
                "Какая аннотация задаёт связь многие-ко-многим?",
                QuestionType.SINGLE_CHOICE,
                15,
                1,
                new String[]{"@ManyToMany", "@OneToMany", "@ManyToOne", "@OneToOne"},
                0
        );

        courseRepository.save(course);

        enrollment(student, course);
        enrollment(student2, course);

        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student2);
        review.setRating(5);
        review.setComment("Отличный курс, много практики по Hibernate.");
        courseReviewRepository.save(review);

        Notification notification = new Notification();
        notification.setRecipient(student);
        notification.setTitle("Добро пожаловать на курс");
        notification.setMessage("Вы записаны на курс \"Spring Boot и Hibernate\".");
        notification.setType(NotificationType.ENROLLMENT);
        notification.setRead(false);
        notificationRepository.save(notification);

        log.info("Demo data created: admin@learning.local, teacher@learning.local, student@learning.local");
    }

    private User createUser(String name, String email, String rawPassword, Role role, String bio) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        if (bio != null) {
            Profile profile = new Profile();
            profile.setUser(user);
            profile.setBio(bio);
            user.setProfile(profile);
        }
        return userRepository.save(user);
    }

    private Category category(String name) {
        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }

    private Tag tag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tagRepository.save(tag);
    }

    private void enrollment(User student, Course course) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollmentRepository.save(enrollment);
    }

    private void addQuestion(
            Quiz quiz,
            String text,
            QuestionType type,
            int points,
            int orderIndex,
            String[] options,
            int... correctIndexes
    ) {
        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(text);
        question.setType(type);
        question.setPoints(points);
        question.setOrderIndex(orderIndex);
        Set<Integer> correct = new LinkedHashSet<>();
        for (int index : correctIndexes) {
            correct.add(index);
        }
        for (int i = 0; i < options.length; i++) {
            AnswerOption option = new AnswerOption();
            option.setQuestion(question);
            option.setText(options[i]);
            option.setCorrect(correct.contains(i));
            option.setOrderIndex(i + 1);
            question.getOptions().add(option);
        }
        quiz.getQuestions().add(question);
    }
}
