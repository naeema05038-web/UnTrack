# API Contract (Member 2)
Format: JSON. Names use camelCase. ONE error format for every /api failure (Student, Admin, Course, Result):
```json
{ "status": 409, "error": "Conflict", "message": "Course code already exists: CSE101", "fieldErrors": null }
```
For bean-validation failures (400) `message` is "Validation failed" and `fieldErrors` is a map, e.g. `{ "credit": "Credit must be greater than zero" }`.
Status codes: 200 OK, 201 Created, 204 No Content, 400 validation, 401 bad login, 404 not found, 409 duplicate / in use.

## Admin
- `POST /api/admin/login` body `{ "username": "admin", "password": "..." }` -> `{ "message": "Login successful", "username": "admin" }`
- `GET /api/admin/students` -> `[ { "id":1, "studentId":"...", "name":"...", "email":"...", "department":"...", "batch":"..." } ]`

## Courses
Request (POST, PUT): `{ "courseCode": "CSE101", "courseName": "Intro to Programming", "credit": 3.0, "capacity": 40 }`
Rules: code required, unique (stored upper-case, max 30); name required (max 100); credit > 0; capacity > 0.
Response: `{ "id": 1, "courseCode": "CSE101", "courseName": "...", "credit": 3.0, "capacity": 40 }`
- `POST /api/courses` -> 201 + course
- `GET /api/courses` (optional `?q=text`) -> list
- `PUT /api/courses/{id}` -> 200 + course
- `DELETE /api/courses/{id}` -> 204 (409 if results exist for the course)

## Results
Request (POST): `{ "studentId": 1, "courseId": 2, "marks": 78.5 }`; (PUT /{id}): `{ "marks": 85 }` (ids ignored)
Rules: marks 0..100 inclusive; one result per student+course (409 on duplicate); student and course must exist (404).
Response: `{ "id":1, "studentId":1, "courseId":2, "marks":78.5, "grade":"A", "gradePoint":3.75 }`
- `POST /api/results` -> 201
- `PUT /api/results/{id}` -> 200
- `GET /api/results/student/{studentId}` -> list
- `GET /api/results/gpa/{studentId}` and `/cgpa/{studentId}` -> `{ "studentId":1, "type":"GPA", "value":3.5, "totalCredits":6.0, "courseCount":2 }`

GPA = all results of the student. CGPA = completed (passed, grade point > 0) courses only. Both credit-weighted, rounded to 2 decimals; 0.0 when there are no results or zero credits.

Note: for the MVP the /api endpoints are not login-protected (so Member 1 can call GET /api/courses). Only /admin/** pages require admin login.

## Student (Member 1)
- `POST /api/students/register` body `{ "studentId", "name", "email", "password" (6-100), "department", "batch" }` -> 201 `{ "id", "studentId", "name", "email", "department", "batch" }`; 400 validation, 409 duplicate email / student ID
- `POST /api/students/login` body `{ "email", "password" }` -> 200 student JSON (starts a session); 401 invalid credentials
