# Database Schema (`unitrack_db`)
| Table | Owner | Columns |
|---|---|---|
| students | Member 1 | id BIGINT PK, student_id VARCHAR(30) unique, name VARCHAR(100), email VARCHAR(100) unique, password VARCHAR(255) (BCrypt hash), department VARCHAR(100), batch VARCHAR(30) |
| admins | Member 2 | id BIGINT PK, username VARCHAR(50) unique, password VARCHAR(255) (PBKDF2 hash) |
| courses | Member 2 | id BIGINT PK, course_code VARCHAR(30) unique, course_name VARCHAR(100), credit DOUBLE (>0), capacity INT (>0), enrolled_count INT (seats taken, kept from the Student module) |
| enrollments | Member 1 | id BIGINT PK, student_id BIGINT FK students.id, course_id BIGINT FK courses.id, status VARCHAR(30) (default ENROLLED); unique (student_id, course_id) |
| results | Member 2 | id BIGINT PK, student_id BIGINT, course_id BIGINT, marks DOUBLE (0-100), grade VARCHAR(5), grade_point DOUBLE; unique (student_id, course_id) |

`ddl-auto=update` creates/updates the tables automatically (fine for the course MVP, not a full production migration strategy).
