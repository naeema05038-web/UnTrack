# Integration Report (Member 1 + Member 2 -> UniTrack-Final)

## Rule followed
Member 1's code and tests were kept as they are. Only what had to change for the two modules to run together was changed. Every change is listed here.

## Changes to Member 1's files
| File | Change | Why |
|---|---|---|
| enrollment/Course.java, enrollment/CourseRepository.java | Deleted | Two Course entities for one `courses` table. The final project has ONE Course: `course/Course.java` (it has Member 1's `enrolledCount` and 3-argument constructor, so his service, page and tests work unchanged). |
| enrollment/EnrollmentService.java | Only imports added (Course, CourseRepository moved to the course package) | Logic untouched. |
| enrollment/EnrollmentRepository.java | Import added + one method `existsByCourse_Id` | Admin course delete is blocked when students are enrolled. |
| enrollment/Enrollment.java | Import added + `status` field (default ENROLLED) | The agreed schema has `enrollments.status`. |
| enrollment/CourseController.java | Class renamed to `StudentCourseController` | Two controllers with the same bean name `courseController`. Routes unchanged. |
| exception/GlobalExceptionHandler.java | Not changed | Admin errors are in a second class `AdminExceptionHandler`. |
| Tests | Not changed, except 3 files where ONLY import lines were changed: `StudentApiControllerTest` (WebMvcTest, MockitoBean, ObjectMapper), `StudentRepositoryTest` (DataJpaTest), `EnrollmentServiceTest` (import of Course and CourseRepository, which moved to the `course` package) | Spring Boot 4 renamed some test packages, and Course moved. No test logic changed. |
| Everything else (student package, DTOs, PasswordConfig, templates, css, .gitignore) | Not changed | |

## Changes to Member 2's files
- `TempStudentDataSource` deleted, replaced by `RepositoryStudentDataSource` (real students and enrollments).
- `GET /` removed from AdminController (the Student module already maps it).
- `CourseService.delete` also checks enrollments. `Course` got the `enrolled_count` column.

## Project settings
- Spring Boot 4.0.10 (Admin pom). Member 1's pom was 3.3.5 and is not used.
- Add to pom.xml `<dependencies>`:
```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```
- One application.properties, no password.

## Sessions
Students: `loggedInStudent` (checked in student controllers). Admin: `ADMIN_USER` (checked by AuthInterceptor for /admin/**).

## Things to tell Member 1
- His TEST_CASES document lists a "course full" test (ET-03) but `EnrollmentServiceTest` only contains two tests (success, duplicate).
- Student pages use `unitrack.css`, admin pages `app.css` (same palette).
