# TrueLessons — учебная платформа (Spring Boot + JPA/Hibernate + PostgreSQL)

Учебный проект: веб-приложение для онлайн-курса. Хранит курсы, модули, уроки, задания,
тесты, записи студентов, решения и отзывы. Реализованы JPA-модель (15 сущностей),
Spring Data JPA репозитории, сервисный слой, REST API, валидация, интеграционные и
unit-тесты, предзаполнение демо-данными, запуск в Docker.

## Стек

- Java 21
- Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Validation, SpringDoc OpenAPI)
- Hibernate (JPA-провайдер)
- PostgreSQL (основная БД), H2 (тесты)
- Gradle (Kotlin DSL)
- Lombok
- Docker / docker-compose

## Структура проекта

```
src/main/java/trueLessons/TrueLessons/
├── common/            # ErrorResponse, GlobalExceptionHandler, исключения
├── config/            # OpenApiConfig, WebConfig, DataInitializer
└── modules/           # предметные модули (по одному на сущность)
    ├── user/          # User, UserRepository, UserService, UserController, dto/
    ├── profile/       # Profile (1-1 с User)
    ├── category/      # Category (1-M с Course)
    ├── tag/           # Tag (M-M с Course через course_tag)
    ├── course/        # Course (центральная сущность)
    ├── enrollment/    # Enrollment (M-M User↔Course через сущность)
    ├── module/        # Module (1-M с Lesson, 1-1 с Quiz)
    ├── lesson/        # Lesson (1-M с Assignment)
    ├── assignment/    # Assignment (1-M с Submission)
    ├── submission/    # Submission (уникальность student+assignment)
    ├── quiz/          # Quiz (1-1 с Module)
    ├── question/      # Question (1-M с AnswerOption)
    ├── answeroption/  # AnswerOption
    ├── quizsubmission/# QuizSubmission (результат теста)
    └── coursereview/  # CourseReview (отзыв)
```

## Модель данных

15 сущностей, связи:
- **1-1:** User↔Profile, Module↔Quiz
- **1-M:** User(teacher)→Course, Category→Course, Course→Module, Module→Lesson,
  Lesson→Assignment, Assignment→Submission, Quiz→Question, Question→AnswerOption,
  Course→Enrollment, Course→CourseReview, User→Enrollment/Submission/QuizSubmission/CourseReview
- **M-M:** Course↔Tag (через `course_tag`), User↔Course (через `Enrollment`)

Все коллекции — `fetch = LAZY`; `@ManyToOne`/`@OneToOne` — явно `LAZY`.
`spring.jpa.open-in-view=false` — сессия закрывается на границе сервиса, что позволяет
воспроизвести `LazyInitializationException` и отработать `JOIN FETCH`/`@EntityGraph`.

## Запуск через Docker (рекомендуется)

В корне проекта:

```bash
docker compose up --build
```

`db` (PostgreSQL) и `app` поднимаются в одной сети. `app` стартует только после
`db: service_healthy` и получает `DB_HOST=db`, `SPRING_PROFILES_ACTIVE=dev`.
`DataInitializer` (профиль `dev`) наполняет БД демо-данными.

Проверка:

```bash
docker compose ps
docker compose logs app --tail 50
curl http://localhost:8080/api/courses
```

Ожидаемо: `db` — `Up (healthy)`, `app` — `Up`; в логах `Demo data initialized...`;
`curl` возвращает курс «Основы Hibernate».

Swagger UI: `http://localhost:8080/swagger-ui.html`
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Остановка:

```bash
docker compose down        # с сохранением данных (том pgdata)
docker compose down -v     # с удалением данных
```

## Локальный запуск (без Docker)

1. Создайте БД в PostgreSQL:

```sql
CREATE DATABASE true_lessons;
```

2. Параметры подключения — в `src/main/resources/application-dev.properties`:
   `DB_URL`, `DB_USER`, `DB_PASSWORD` (переменные окружения; дефолты —
   `localhost:5432/true_lessons`, `postgres`/`postgres`).

3. Запуск:

```bash
./gradlew bootRun
```

Приложение слушает `http://localhost:8080`. Профиль по умолчанию — `dev`.

## REST API (основные эндпоинты)

| Метод | Путь | Описание |
|---|---|---|
| POST | `/api/users` | создать пользователя |
| GET | `/api/users`, `/api/users/{id}`, `/api/users/by-email?email=` | чтение |
| PUT/DELETE | `/api/users/{id}` | обновить/удалить |
| POST | `/api/courses` | создать курс (teacherId, categoryId, tagIds) |
| GET | `/api/courses`, `/api/courses/{id}`, `/api/courses/{id}/structure` | чтение (structure — с JOIN FETCH) |
| PUT/DELETE | `/api/courses/{id}` | обновить/удалить |
| POST | `/api/enrollments` | записать студента (уникальность user+course) |
| DELETE | `/api/enrollments?userId=&courseId=` | отписаться |
| GET | `/api/enrollments/by-course/{courseId}`, `/by-user/{userId}` | списки |
| POST | `/api/assignments` | создать задание |
| POST | `/api/submissions` | сдать решение (уникальность student+assignment) |
| PUT | `/api/submissions/{id}/grade` | оценить |
| GET | `/api/submissions/by-assignment/{id}`, `/by-student/{id}` | списки |
| POST | `/api/quizzes` | создать тест (1-1 с модулем) |
| POST | `/api/quizzes/take` | пройти тест (`answers: {questionId: optionId}`) |
| GET | `/api/quizzes/{quizId}/submissions`, `/submissions/by-student/{id}` | результаты |
| CRUD | `/api/categories`, `/api/tags`, `/api/modules`, `/api/lessons`, `/api/questions`, `/api/answer-options`, `/api/profiles`, `/api/course-reviews` | остальные сущности |

Ошибки: `404` (`NotFoundException`), `409` (`ConflictException` — дубликаты),
`400` (`ValidationException` / `MethodArgumentNotValidException`), `500` — fallback.
Все обрабатываются централизованно в `GlobalExceptionHandler`.

## Тестирование

```bash
./gradlew clean test
```

- **Интеграционные** (`IntegrationCrudTest`): create/read/update/delete, каскады,
  уникальность записи и сдачи, 404.
- **Ленивая загрузка** (`LazyLoadingTest`): `LazyInitializationException` вне транзакции,
  «лечение» через `JOIN FETCH` и `@EntityGraph`.
- **Unit** (`*ServiceTest`): бизнес-правила на Mockito — дубликаты, роли, оценка,
  подсчёт балла теста.
- Тестовый профиль — `test` (`src/test/resources/application-test.properties`): H2 в режиме
  PostgreSQL, `ddl-auto=create-drop`.

## Переменные окружения

| Переменная | Назначение | Дефолт (dev) |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | активный профиль | `dev` |
| `DB_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/true_lessons` |
| `DB_HOST` | хост БД (для compose — `db`) | `localhost` |
| `DB_PORT` | порт БД | `5432` |
| `DB_NAME` | имя БД | `true_lessons` |
| `DB_USER` | пользователь БД | `postgres` |
| `DB_PASSWORD` | пароль БД | `postgres` |
| `SERVER_PORT` | порт приложения | `8080` |

## Известные ограничения

- Аутентификация/авторизация (Spring Security) не подключена — все эндпоинты открыты.
- Удаление курса запрещено при наличии записей/отзывов (`ConflictException`);
  удаление задания — при наличии решений.
- Повторное прохождение теста не запрещено (в модели нет уникальности student+quiz).