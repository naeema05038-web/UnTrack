# UniTrack - Student Module Testing Documentation

## 1. Testing Overview
To ensure the reliability, security, and correctness of the UniTrack application (Member 1 - Student Module), we have implemented **Industry-Standard Testing**. This document outlines the testing strategies and specific test cases applied to the project.

**Frameworks & Tools Used:**
*   **JUnit 5:** Core testing framework for writing and running tests.
*   **Mockito:** Used for Unit Testing to mock dependencies (like database repositories).
*   **Spring Boot Test (`@WebMvcTest`):** Used for Integration Testing of REST APIs.
*   **Spring Boot Test (`@DataJpaTest`):** Used for Database/Repository Testing (using H2 in-memory DB).
*   **Jakarta Validation:** Used for form input boundary value testing.

**Testing Levels Implemented:**
1.  **Unit Testing:** Testing individual service logic in isolation.
2.  **Integration Testing:** Testing API endpoints, HTTP status codes, and JSON responses.
3.  **Repository Testing:** Testing JPA database queries.
4.  **Validation Testing:** Testing input boundaries (e.g., invalid emails, short passwords).

---

## 2. Test Cases Summary

### A. Student Service Unit Tests (`StudentServiceTest.java`)
| Test ID | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- |
| UT-01 | Register a new student with valid details. | Student is saved. Returns `StudentResponse` with correct email and ID. | ✅ PASS |
| UT-02 | Register with an already existing email. | Throws `DuplicateResourceException` with message "Email is already registered". | ✅ PASS |
| UT-03 | Login with correct email and password. | Returns `StudentResponse`. | ✅ PASS |
| UT-04 | Login with incorrect password. | Throws `InvalidCredentialsException` with message "Invalid email or password". | ✅ PASS |

### B. Student API Integration Tests (`StudentApiControllerTest.java`)
| Test ID | Test Scenario | Expected HTTP Status | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| IT-01 | POST `/api/students/register` with valid payload. | `201 CREATED` | JSON response contains the registered student's email. | ✅ PASS |
| IT-02 | POST `/api/students/register` with invalid email & short password. | `400 BAD REQUEST` | JSON response contains `"Validation failed"` and field errors. | ✅ PASS |
| IT-03 | POST `/api/students/register` with duplicate email. | `409 CONFLICT` | JSON response contains `"Email is already registered"`. | ✅ PASS |

### C. Student Repository Tests (`StudentRepositoryTest.java`)
| Test ID | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- |
| RT-01 | Save a student and find them by email. | Returns `Optional<Student>` containing the correct student. | ✅ PASS |
| RT-02 | Check if an email exists in the database. | Returns `true` for existing email, `false` for non-existing email. | ✅ PASS |

### D. Validation Boundary Value Tests (`StudentValidationTest.java`)
| Test ID | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- |
| VT-01 | Register with valid details. | Validation passes (0 violations). | ✅ PASS |
| VT-02 | Register with invalid email formats (e.g., "invalid-email", "john@"). | Validation fails (violations present). | ✅ PASS |
| VT-03 | Register with blank name (empty spaces). | Validation fails due to `@NotBlank`. | ✅ PASS |
| VT-04 | Register with short password (less than 6 characters). | Validation fails due to `@Size`. | ✅ PASS |
| VT-05 | Register with exactly 6-character password (boundary). | Validation passes. | ✅ PASS |

### E. Enrollment & Course Tests (`EnrollmentServiceTest.java`)
| Test ID | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- |
| ET-01 | Enroll a student in an available course. | Enrollment is saved, and course `enrolledCount` is incremented. | ✅ PASS |
| ET-02 | Duplicate Enrollment Prevention: Student tries to enroll in the same course twice. | Throws `RuntimeException` with message "You are already enrolled in this course!". | ✅ PASS |
| ET-03 | Course Capacity Validation: Student tries to enroll in a full course. | Throws `RuntimeException` with message "Course is full! No seats available.". | ✅ PASS |

---

## 3. Viva / Presentation Quick Notes
*   **Why Mockito for Service?** To test business logic (like duplicate email checks) without actually hitting the real database, making tests fast and isolated.
*   **Why MockMvc for Controller?** To verify that our REST API returns correct HTTP Status Codes (200, 201, 400, 409), which is crucial for frontend integration.
*   **What is Boundary Value Analysis (BVA)?** Testing the edges of input limits. For example, our password requires a minimum of 6 characters. We tested 5 characters (Fail) and exactly 6 characters (Pass).
*   **Database Testing:** Used H2 in-memory database so we can test queries (`findByEmail`) without affecting the real XAMPP MySQL data.