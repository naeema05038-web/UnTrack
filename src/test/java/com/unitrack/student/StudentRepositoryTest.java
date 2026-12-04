package com.unitrack.student;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void testFindByEmail() {
        // 1. Save a student
        Student student = new Student();
        student.setStudentId("REPO-01");
        student.setName("Repo User");
        student.setEmail("repo@test.com");
        student.setPassword("hashed_pass");
        student.setDepartment("CSE");
        student.setBatch("Batch 1");
        studentRepository.save(student);

        // 2. Find by email
        Optional<Student> found = studentRepository.findByEmail("repo@test.com");

        // 3. Assertions
        assertTrue(found.isPresent());
        assertEquals("Repo User", found.get().getName());
    }

    @Test
    void testExistsByEmail() {
        Student student = new Student();
        student.setStudentId("REPO-02");
        student.setName("Repo User 2");
        student.setEmail("exists@test.com");
        student.setPassword("hashed_pass");
        studentRepository.save(student);

        assertTrue(studentRepository.existsByEmail("exists@test.com"));
        assertFalse(studentRepository.existsByEmail("notfound@test.com"));
    }
}
