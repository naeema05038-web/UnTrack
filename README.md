# UniTrack: University Course Registration and Academic Management System

Java 17, Spring Boot 4.0.10, Maven, MySQL, Spring Data JPA, Thymeleaf, JUnit 5, Mockito. Package `com.unitrack`, database `unitrack_db`.
## Screenshots

### Admin
| Login | Dashboard |
|---|---|
| ![Admin Login](screenshots/admin_login.png) | ![Admin Dashboard](screenshots/admin_dashboard.png) |

### Student
| Login | Dashboard |
|---|---|
| ![Student Login](screenshots/STUDENT_LOGIN.png) | ![Student Dashboard](screenshots/stu_dashboard.png) |


## Modules
- **Student (Member 1):** registration, login/logout, dashboard, browse courses, enroll (duplicate and capacity checks), My Courses.
- **Admin & Academic (Member 2):** admin login/logout, dashboard, student list, course CRUD, results with marks validation, grades, GPA/CGPA.

## Run
1. Start MySQL (XAMPP) and create the database: `CREATE DATABASE unitrack_db;`
2. Check `src/main/resources/application.properties` (XAMPP default: user `root`, empty password). Never commit a real password.
3. Run `UniTrackApplication` in IntelliJ, open http://localhost:8080
   - Students: http://localhost:8080/login (register first)
   - Admin: http://localhost:8080/admin/login, user `admin`, password `admin123` (created on first start, stored hashed)
4. Run tests: IntelliJ > right-click `src/test/java` > Run All Tests.

## Pages
| Student | Admin |
|---|---|
| /login, /register, /dashboard, /courses, /courses/my-courses | /admin/login, /admin/dashboard, /admin/students, /admin/courses (+ /new, /{id}/edit), /admin/results, /admin/gpa |

## Documents
API_CONTRACT.md, DATABASE_SCHEMA.md, INTEGRATION_NOTES.md, TEST_CASES.md

## Grading scale
`GradeScale.java` uses a standard 4.00 scale (A+ = 80-100 = 4.00 ... F below 40). It is kept in one file so it is easy to change.

## Team
Member 1: Student module. Member 2: Admin & Academic module.
