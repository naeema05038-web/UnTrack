# UniTrack - Student Management Module

UniTrack is a University Course Registration and Academic Management System. This repository contains the **Student Module (Member 1)** developed as an independent project using **Spring Boot**.

## 🚀 Features Implemented
1. **Student Registration & Login:** Secure password hashing using BCrypt.
2. **Student Dashboard:** Personalized dashboard for logged-in users.
3. **Course Management:** View available courses and search.
4. **Course Enrollment:** Students can enroll in courses.
5. **Duplicate Prevention:** Students cannot enroll in the same course twice.
6. **Capacity Validation:** Courses cannot be overbooked (seat limit check).
7. **My Courses:** View the list of enrolled courses.
8. **Logout:** Secure session invalidation.

## 🛠️ Technology Stack
*   **Backend:** Java 17, Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Spring Security Crypto)
*   **Frontend:** Thymeleaf, HTML5, CSS3
*   **Database:** MySQL (XAMPP / MariaDB compatible)
*   **Testing:** JUnit 5, Mockito, MockMvc, H2 Database (for repository tests)

## 📁 Project Structure
```text
src/
├── main/
│   ├── java/com/unitrack/
│   │   ├── config/          # Password configuration
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── exception/       # Global Exception Handler
│   │   ├── student/         # Student Entity, Repo, Service, Controllers
│   │   └── enrollment/      # Course & Enrollment Entity, Repo, Service, Controllers
│   └── resources/
│       ├── templates/       # HTML files (Thymeleaf)
│       └── static/css/      # CSS styling
└── test/
    └── java/com/unitrack/   # Unit, Integration, and Validation Tests

⚙️ How to Run
Start XAMPP and make sure MySQL is running (Green).

Open phpMyAdmin and create a database named unitrack_db.

Run the SQL command to insert default courses (or let Hibernate create the tables first, then insert).

Update src/main/resources/application.properties if your XAMPP port or password is different.

Open the project in IntelliJ IDEA.

Run UniTrackApplication.java.

Open browser and go to http://localhost:8080.

🧪 Testing
This project follows Industry-Standard Testing practices:

Unit Testing: StudentServiceTest.java (Mockito)

Integration Testing: StudentApiControllerTest.java (MockMvc)

Repository Testing: StudentRepositoryTest.java (@DataJpaTest)

Validation Testing: StudentValidationTest.java (Boundary Value Analysis)

Enrollment Testing: EnrollmentServiceTest.java (Mockito)

For detailed test cases, see TEST_CASES.md.

👨‍💻 Developer
Member 1
Course: Software Engineering
UniTrack Team Project

This project was developed as part of the UniTrack Academic Management System.

text

---

### Kivabe Add Korbe:
1. IntelliJ te project er ekdom upore (root folder e) Right-Click koro.
2. **New -> File** e click koro.
3. Name dao: `README.md` (exact ei nam, `.txt` lagbe na).
4. Code ta paste koro ar save koro.
5. Ekhon GitHub e push koro (`Ctrl + Shift + K`).

Eta thakle teacher GitHub e dhuklei prothome ei page ta dekhbe, ar tomar project er features, technology, ar testing shob ek jaygay dekhte parbe. Marks e khub bhalo asbe! 🚀
