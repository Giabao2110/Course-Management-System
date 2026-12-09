# Course Management System

[![CI](https://github.com/Giabao2110/Course-Management-System/actions/workflows/ci.yml/badge.svg)](https://github.com/Giabao2110/Course-Management-System/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 3.3](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)

A server-rendered web application for publishing online courses. Admins manage
categories, courses, lessons, instructors and students; students browse the
catalogue, follow their enrolled courses and leave reviews. Spring Security
enforces two portals, `admin` and `student`; instructors are stored as users with
role `instructor` and linked to the courses they teach.

**Live demo (read-only, synthetic data):** <https://courses.bidhub.duckdns.org/>
The demo runs a separate read-only "demo" profile with an in-memory H2 database
and six sample courses. Login, registration and all admin/write endpoints are
disabled there, so it shows the catalogue and lesson pages only. That demo
profile is kept outside this branch; this repository contains the full
application.

## Tech stack

| Area | Technology |
| --- | --- |
| Language / runtime | Java 21 |
| Framework | Spring Boot 3.3.6 (Web MVC, Data JPA, Security) |
| View | Thymeleaf templates, Bootstrap, plain JavaScript |
| Database | Microsoft SQL Server (original setup), H2 in-memory (default when no datasource is configured, and in tests) |
| Password storage | BCrypt (`BCryptPasswordEncoder`) |
| Build / test | Maven Wrapper, JUnit 5, Mockito, Spring MockMvc, Spring Security Test |
| CI | GitHub Actions (`.github/workflows/ci.yml`) |

## Data model

Seven JPA entities in `models/` (table names match the class names):

```mermaid
erDiagram
    USERS ||--o{ COURSES : "teaches (instructor_id)"
    CATEGORIES ||--o{ COURSES : "groups (category_id)"
    COURSES ||--o{ LESSONS : "contains (course_id)"
    USERS ||--o{ ENROLLMENTS : "enrols (user_id)"
    COURSES ||--o{ ENROLLMENTS : "has (course_id)"
    USERS ||--o{ REVIEWS : "writes (user_id)"
    COURSES ||--o{ REVIEWS : "receives (course_id)"
    USERS ||--o| SPECIALIZATIONS : "has (user_id)"

    USERS {
        int user_id PK
        string username UK
        string password "BCrypt hash"
        string firstname
        string lastname
        string phone
        string email UK
        string avatar
        string role "admin | instructor | student"
        datetime date_created
    }
    CATEGORIES {
        int category_id PK
        string name
    }
    COURSES {
        int course_id PK
        string name
        string description
        int category_id FK
        int instructor_id FK
        datetime created_at
        string skill_level
        string status "draft | published"
        int duration
        string image
    }
    LESSONS {
        int lesson_id PK
        int course_id FK
        string title
        string video_url
        string description
        int duration
    }
    ENROLLMENTS {
        int enroll_id PK
        int user_id FK
        int course_id FK
        datetime enroll_at
        string status "learning | completed | dropped"
    }
    REVIEWS {
        int review_id PK
        int user_id FK
        int course_id FK
        int rating "1-5"
        string comment
        datetime review_date
    }
    SPECIALIZATIONS {
        int specialization_id PK
        int user_id FK
        string specialization_name
    }
```

Design notes:

- `Enrollments` is the join entity of the many-to-many relation between students
  and courses. It is modelled as its own entity (not `@ManyToMany`) because the
  relation carries data: enrolment time and progress status.
- One `Users` table holds every role, with a `role` column. This keeps
  authentication in one place; role-specific data lives in separate tables
  (`Specializations` for instructors).
- Average rating and review count are calculated from `Reviews` in
  `ReviewService` and kept as `@Transient` fields on `Courses`, so they are not
  stored twice.

## Architecture

The code follows a classic layered Spring MVC structure under
`course-management-system/src/main/java/com/example/course_management_system/`:

```mermaid
flowchart LR
    Browser -->|HTTP| Filter[Spring Security filter chain<br/>config/SecurityConfig]
    Filter --> C[controllers/<br/>Admin, Course, Home, User]
    C --> S[services/<br/>Course, Enrollment, Review, Lesson,<br/>User, Category, Specialization, Auth]
    S --> R[repositories/<br/>Spring Data JPA interfaces]
    R --> DB[(SQL Server / H2)]
    C -->|Model| V[Thymeleaf templates]
```

| Layer | Responsibility | Examples |
| --- | --- | --- |
| `controllers` | Map URLs to handlers, read request parameters, fill the `Model`, choose a view | `CourseController#courseDetail` builds the course page, returns 404 for unknown ids |
| `services` | Business logic and aggregation over repositories | `ReviewService#calculateAverageRating`, `EnrollmentService`, `PasswordMigrationService` |
| `repositories` | Data access through Spring Data JPA derived queries | `EnrollmentRepository#findByUser_UserIdAndStatus` |
| `models` | JPA entities and the `CustomUserDetails` adapter for Spring Security | `Courses`, `Enrollments` |
| `config` | Security rules, password encoder, optional startup migration | `SecurityConfig`, `PasswordMigrationRunner` |

### Patterns used

- **MVC** with server-side rendering (controllers + Thymeleaf views, shared
  fragments for navbar/sidebar/footer).
- **Repository pattern** via Spring Data JPA interfaces; queries are derived from
  method names, with one explicit JPQL query in `UsersRepository#findByRole`.
- **Service layer** between controllers and repositories.
- **Dependency injection** by Spring (constructor injection in most services and
  controllers; some classes still also use field injection).
- **Adapter**: `CustomUserDetails` wraps the `Users` entity as a Spring Security
  `UserDetails`; `CustomUserDetailsService` loads it by username.
- **Role-based access control** in `SecurityFilterChain`: `/admin/**` requires
  `admin`, `/student/**` requires `student`, after login users are redirected by role.
- **Strategy (via interface)**: the app depends on the `PasswordEncoder`
  interface; the implementation is BCrypt.

## Security

- Passwords are hashed with BCrypt. The first version of the project used
  `NoOpPasswordEncoder` (plain text); this was replaced.
- **Migrating an existing database:** rows created by the old version still hold
  plain-text passwords. Back up the database, then start the app once with

  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.arguments=--app.security.migrate-legacy-passwords=true
  ```

  `PasswordMigrationService` re-hashes every value that is not already a BCrypt
  hash and logs how many rows changed. It is idempotent, so a second run changes
  nothing. Turn the flag off afterwards.

Known limitations (not fixed yet):

- Some state-changing admin actions use `GET` links (for example
  `/admin/delete-course/{id}`), which bypasses CSRF protection; they should be
  `POST`/`DELETE` forms.
- `/student/update-profile` takes `userId` from the form instead of the logged-in
  user, so ownership is not enforced on the server.
- There is no database unique constraint on `(user_id, course_id)` in
  `Enrollments`.
- The registration page has no backend handler yet.

## Running locally

Requirements: JDK 21. Maven is not needed; the Maven Wrapper downloads it.

```bash
git clone https://github.com/Giabao2110/Course-Management-System.git
cd Course-Management-System/course-management-system
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Open <http://localhost:8080>. Without any datasource settings Spring Boot starts
an empty in-memory H2 database (tables are created from the entities and lost on
exit).

To use SQL Server, create `src/main/resources/application.properties` (it is
git-ignored) with your own values, for example:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=CMS;encrypt=true;trustServerCertificate=true
spring.datasource.username=<user>
spring.datasource.password=<password>
spring.jpa.hibernate.ddl-auto=update
```

## Tests

```bash
cd course-management-system
./mvnw test
```

19 tests in 6 classes:

| Test class | Type | What it checks |
| --- | --- | --- |
| `config/SecurityConfigTest` | `@WebMvcTest` with the real `SecurityConfig` | encoder is BCrypt with unique salts; form login against a BCrypt hash; role-based redirect (`admin` → `/admin`, `student` → `/`); wrong password rejected; anonymous user sent to login; `student` gets 403 on an admin endpoint |
| `controllers/CourseControllerTest` | `@WebMvcTest` | public catalogue view and model attributes; unknown course id → 404; non-numeric id → 400 |
| `services/PasswordMigrationServiceTest` | unit (Mockito) | plain text is re-hashed and still verifies; second run is a no-op; BCrypt detection |
| `services/ReviewServiceTest` | unit (Mockito) | average rating with no reviews, rounding to one decimal, review count |
| `services/EnrollmentServiceTest` | unit (Mockito) | enrolments by user and status, empty result, enrolments by course |
| `CourseManagementSystemApplicationTests` | `@SpringBootTest` | application context starts on H2 |

GitHub Actions runs `./mvnw -B test` on JDK 21 for every push and pull request
and uploads the Surefire reports.

## My contribution

This was a university course project built in 10/2024–12/2024. My part was the
**database and backend**: the relational data model and JPA entities, the Spring
Data repositories, and the service/controller logic behind it.

About the git history: the original code was uploaded in a single commit
(`8a6c4dc`, June 2025), followed by two README-only commits. Because of that, the
history does not show who wrote which file, and this README does not claim
authorship of individual files beyond the description above.

Changes in the `improve/security-tests-20261209` branch (December 2026):

- Replaced `NoOpPasswordEncoder` with `BCryptPasswordEncoder` and added an opt-in,
  idempotent migration for plain-text passwords.
- Return HTTP 404 instead of an unhandled exception for an unknown course id.
- Added web-layer and unit tests (from 1 to 19 tests) and a GitHub Actions workflow.
- Rewrote this README (data model, architecture, run and test instructions).

### AI assistance

The December 2026 changes were made with help from an AI coding assistant
(Claude): it drafted the migration service, the tests, the CI workflow and this
README, and I am responsible for reviewing and explaining every change before it is
merged. `EnrollmentServiceTest` and the BCrypt change were
first written in a local working copy and moved into this branch. The live demo's
read-only profile and sample content were also adapted with AI help.
