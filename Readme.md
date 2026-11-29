# Учебная платформа — backend-приложение

## О проекте

Локальное Spring Boot-приложение для учебной платформы. Система хранит структуру курсов и учебных материалов, управляет пользователями (студентами, преподавателями и администраторами), записывает студентов на курсы, принимает домашние задания и проводит тесты.

Проект создан как учебный пример работы с Hibernate/JPA: в нём реализованы все основные виды связей, ленивая загрузка коллекций, каскадные операции, Spring Data JPA-репозитории, сервисный слой с бизнес-логикой и REST API.

## Возможности

- Управление пользователями и профилями, роли `STUDENT`, `TEACHER`, `ADMIN`.
- Создание курсов с категорией, преподавателем и тегами.
- Модули, уроки, учебные материалы и домашние задания.
- Запись студентов на курс, отмена и завершение обучения.
- Отправка решений, проверка и выставление оценок.
- Тесты с вопросами, вариантами ответов, подсчётом баллов и сохранением результатов.
- Отзывы студентов о курсах.
- Уведомления пользователей.
- Централизованная обработка ошибок через `@RestControllerAdvice`.
- Валидация входных данных на основе OpenAPI-спецификации.

## Стек технологий

- Java 25
- Gradle 9.8.2
- Spring Boot 4.1.2
- Spring Security (HTTP Basic, роли, method security)
- Spring Data JPA / Hibernate 7
- PostgreSQL
- Flyway
- Lombok, MapStruct
- OpenAPI Generator
- springdoc-openapi / Swagger UI
- JUnit 5, Mockito, AssertJ, Zonky Embedded PostgreSQL

## Структура проекта

```text
src/main/java/com/example/learningplatform
├── api/model              # DTO, сгенерированные OpenAPI Generator
├── config                 # Security, demo data, embedded PostgreSQL
├── domain                 # 18 JPA-сущностей и enum-типы
├── repository             # Spring Data JPA-репозитории
├── service                # бизнес-логика и транзакции
├── mapper                 # MapStruct-мапперы
└── web                    # REST-контроллеры
src/main/resources
├── db/migration           # Flyway-миграции
├── static/openapi         # исходная OpenAPI-спецификация
├── application.yml        # основная конфигурация
├── application-dev.yml    # SQL-логи и демо-данные
├── application-test.yml   # тестовый профиль (в src/test/resources)
└── application-embedded.yml
src/test/java
├── ...IntegrationTest      # интеграционные тесты на PostgreSQL
└── service/UserServiceTest # unit-тесты сервисов
```

## Запуск

### Вариант 1. Встроенный PostgreSQL (без установки СУБД)

```bash
./gradlew bootRun --args='--spring.profiles.active=embedded'
```

Профиль `embedded` поднимает локальный PostgreSQL через Zonky Embedded PostgreSQL и автоматически применяет Flyway-миграции.

### Вариант 2. Внешний PostgreSQL

Создайте базу `learning_platform` или запустите `docker compose up -d`, затем:

```bash
./gradlew bootRun
```

Для SQL-логов и демо-данных можно использовать профиль `dev`:

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Параметры подключения задаются переменными окружения:

```bash
DB_URL=jdbc:postgresql://localhost:5432/learning_platform
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

Значения по умолчанию находятся в `src/main/resources/application.yml`. Чувствительные параметры не зашиты в код и могут быть переопределены через окружение.

### Тесты

```bash
./gradlew test
```

Интеграционные тесты запускают реальный PostgreSQL через embedded-библиотеку, поднимают Spring-контекст, применяют Flyway-миграции и проверяют схему, CRUD, каскады и бизнес-сценарии.

## API и OpenAPI

Единый источник контракта REST API:

```text
src/main/resources/static/openapi/learning-platform.yaml
```

Из этого файла OpenAPI Generator генерирует Java DTO в пакет `com.example.learningplatform.api.model`. В спецификации описаны:

- тела запросов и ответов;
- обязательные поля и ограничения валидации;
- HTTP-коды успешных ответов и ошибок (`400`, `401`, `403`, `404`, `409`, `500`);
- схема `ProblemDetail` для централизованных ошибок;
- Basic Auth.

Swagger UI использует именно этот YAML-файл:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Спецификация: http://localhost:8080/openapi/learning-platform.yaml

## Демо-данные

При первом запуске `DemoDataService` заполняет базу демонстрационными данными: пользователями, курсом, модулями, уроками, материалами, заданием, тестом с вопросами, записями на курс, отзывом и уведомлением.

Демо-пользователи:

| Роль | Email | Пароль |
|---|---|---|
| Администратор | `admin@learning.local` | `admin123` |
| Преподаватель | `teacher@learning.local` | `teacher123` |
| Студент | `student@learning.local` | `student123` |
| Студент | `student2@learning.local` | `student123` |

Демо-данные отключаются через `DEMO_DATA=false`.

## Демонстрация Lazy Loading

В приложении отключён `open-in-view`, поэтому обращение к ленивым коллекциям вне транзакции приводит к `LazyInitializationException`.

- `GET /api/demo/lazy/{courseId}/inside` — загрузка внутри транзакции;
- `GET /api/demo/lazy/{courseId}/outside` — обращение вне транзакции, ошибка 500;
- `GET /api/demo/lazy/{courseId}/entity-graph` — загрузка через `@EntityGraph`.

## Диаграмма сущностей

```mermaid
erDiagram
    USER {
        bigint id PK
        string name
        string email UK
        string password_hash
        string role
        string phone
        datetime created_at
        datetime updated_at
    }

    PROFILE {
        bigint id PK
        bigint user_id FK,UK
        string bio
        string avatar_url
        string location
        string phone
        date birth_date
    }

    CATEGORY {
        bigint id PK
        string name UK
    }

    TAG {
        bigint id PK
        string name UK
    }

    COURSE {
        bigint id PK
        string title
        string description
        string duration
        date start_date
        bigint category_id FK
        bigint teacher_id FK
        datetime created_at
    }

    ENROLLMENT {
        bigint id PK
        bigint student_id FK
        bigint course_id FK
        datetime enrolled_at
        string status
        datetime completed_at
    }

    MODULE {
        bigint id PK
        bigint course_id FK
        string title
        int order_index
        string description
    }

    LESSON {
        bigint id PK
        bigint module_id FK
        string title
        string content
        string video_url
        int order_index
    }

    LESSON_MATERIAL {
        bigint id PK
        bigint lesson_id FK
        string title
        string url
        string description
    }

    ASSIGNMENT {
        bigint id PK
        bigint lesson_id FK
        string title
        string description
        datetime due_date
        int max_score
    }

    SUBMISSION {
        bigint id PK
        bigint assignment_id FK
        bigint student_id FK
        datetime submitted_at
        string content
        int score
        string feedback
        string status
    }

    QUIZ {
        bigint id PK
        bigint module_id FK
        bigint course_id FK
        string title
        int time_limit
        datetime created_at
    }

    QUESTION {
        bigint id PK
        bigint quiz_id FK
        string text
        string type
        int points
        int order_index
    }

    ANSWER_OPTION {
        bigint id PK
        bigint question_id FK
        string text
        boolean is_correct
        int order_index
    }

    QUIZ_SUBMISSION {
        bigint id PK
        bigint quiz_id FK
        bigint student_id FK
        int score
        int max_score
        datetime taken_at
    }

    QUIZ_ANSWER {
        bigint id PK
        bigint quiz_submission_id FK
        bigint question_id FK
        bigint selected_option_id FK
        boolean is_correct
    }

    COURSE_REVIEW {
        bigint id PK
        bigint course_id FK
        bigint student_id FK
        int rating
        string comment
        datetime created_at
    }

    NOTIFICATION {
        bigint id PK
        bigint recipient_id FK
        string title
        string message
        string type
        boolean is_read
        datetime created_at
    }

    COURSE_TAG {
        bigint course_id FK
        bigint tag_id FK
    }

    USER ||--o| PROFILE : "имеет профиль"
    USER ||--o{ COURSE : "преподаёт"
    USER ||--o{ ENROLLMENT : "записан на курсы"
    USER ||--o{ SUBMISSION : "отправляет решения"
    USER ||--o{ QUIZ_SUBMISSION : "проходит тесты"
    USER ||--o{ COURSE_REVIEW : "пишет отзывы"
    USER ||--o{ NOTIFICATION : "получает уведомления"

    CATEGORY ||--o{ COURSE : "содержит курсы"

    COURSE }o--|| CATEGORY : "относится к категории"
    COURSE }o--|| USER : "ведётся преподавателем"
    COURSE ||--o{ MODULE : "содержит модули"
    COURSE ||--o{ ENROLLMENT : "имеет записи"
    COURSE ||--o{ COURSE_REVIEW : "имеет отзывы"
    COURSE ||--o{ QUIZ : "может иметь финальные тесты"
    COURSE }o--o{ TAG : "помечен тегами"

    ENROLLMENT }o--|| USER : "студент"
    ENROLLMENT }o--|| COURSE : "курс"

    MODULE }o--|| COURSE : "принадлежит курсу"
    MODULE ||--o{ LESSON : "содержит уроки"
    MODULE ||--o{ QUIZ : "содержит тесты модуля"

    LESSON }o--|| MODULE : "принадлежит модулю"
    LESSON ||--o{ LESSON_MATERIAL : "содержит материалы"
    LESSON ||--o{ ASSIGNMENT : "содержит задания"

    ASSIGNMENT }o--|| LESSON : "принадлежит уроку"
    ASSIGNMENT ||--o{ SUBMISSION : "получает решения"

    SUBMISSION }o--|| ASSIGNMENT : "решение по заданию"
    SUBMISSION }o--|| USER : "автор решения"

    QUIZ }o--o| MODULE : "тест модуля"
    QUIZ }o--o| COURSE : "тест курса"
    QUIZ ||--o{ QUESTION : "содержит вопросы"
    QUIZ ||--o{ QUIZ_SUBMISSION : "имеет результаты"

    QUESTION }o--|| QUIZ : "принадлежит тесту"
    QUESTION ||--o{ ANSWER_OPTION : "имеет варианты"

    QUIZ_SUBMISSION }o--|| QUIZ : "результат теста"
    QUIZ_SUBMISSION }o--|| USER : "студент"
    QUIZ_SUBMISSION ||--o{ QUIZ_ANSWER : "содержит выбранные ответы"

    QUIZ_ANSWER }o--|| QUESTION : "вопрос"
    QUIZ_ANSWER }o--o| ANSWER_OPTION : "выбранный вариант"

    COURSE_TAG }o--|| COURSE : "связывает"
    COURSE_TAG }o--|| TAG : "связывает"
```

## Соответствие критериям (самопроверка)

| № | Критерий | Баллы | Комментарий |
|---|---|---|---|
| 1 | Модель данных (15–20 сущностей, 1-1, 1-M, M-M) | 6/6 | 18 сущностей, связи `User–Profile` (1-1), курсы/модули/уроки (1-M), `Course–Tag` (M-M), `Enrollment` как промежуточная сущность |
| 2 | Репозитории и CRUD | 5/5 | Репозитории для всех сущностей, CRUD через сервисы, каскады и обработка ограничений |
| 3 | Управление курсами и контентом | 4/4 | Курс с категорией и преподавателем, модули, уроки, материалы, загрузка связанных данных |
| 4 | Запись на курс | 3/3 | Уникальность записи, отмена, завершение, списки студентов и курсов |
| 5 | Задания и решения | 3/3 | Создание заданий, отправка, запрет повторной отправки, просмотр и оценка |
| 6 | Тесты и викторины | 3/3 | Quiz, Question, AnswerOption, QuizSubmission, QuizAnswer, подсчёт баллов и сохранение результатов |
| 7 | Конфигурация PostgreSQL | 3/3 | `application.yml`, профили `embedded`/`test`, параметры через переменные окружения |
| 8 | Интеграционное тестирование CRUD | 3/3 | Spring Boot + реальный PostgreSQL (Zonky embedded), проверка схемы, CRUD и каскадов |
| 9 | REST API | 5/5 | Полный набор эндпойнтов, корректные HTTP-методы/коды, `ProblemDetail`, OpenAPI-контракт |
| 10 | Валидация и обработка ошибок | 3/3 | Валидация из OpenAPI-спецификации, централизованный `@RestControllerAdvice` |
| 11 | Предзаполнение данными | 2/2 | `DemoDataService` создаёт пользователей, курс, модули, уроки, задание, тест, отзыв и уведомление |
| 12 | Unit + интеграционные тесты | 3/3 | Unit-тесты сервисов (Mockito) и интеграционные тесты на PostgreSQL |
| **Итого** | | **43/43** | |
