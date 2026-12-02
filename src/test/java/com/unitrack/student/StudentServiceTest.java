package com.unitrack.student;

import com.unitrack.dto.StudentLoginRequest;
import com.unitrack.dto.StudentRegisterRequest;
import com.unitrack.dto.StudentResponse;
import com.unitrack.exception.DuplicateResourceException;
import com.unitrack.exception.InvalidCredentialsException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    // Helper: always builds a request with ALL fields set (avoids NullPointerException)
    private StudentRegisterRequest buildValidRequest() {
        StudentRegisterRequest request = new StudentRegisterRequest();
        request.setStudentId("STU-01");
        request.setName("Test User");
        request.setEmail("test@test.com");
        request.setPassword("password123");
        request.setDepartment("CSE");
        request.setBatch("Batch 1");
        return request;
    }

    // ---------------- Registration ----------------

    // TC-REG-01: Happy path
    @Test
    void testRegisterSuccess() {
        StudentRegisterRequest request = buildValidRequest();

        when(studentRepository.existsByEmail(anyString())).thenReturn(false);
        when(studentRepository.existsByStudentId(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");

        Student savedStudent = new Student();
        savedStudent.setId(1L);
        savedStudent.setEmail("test@test.com");

        when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);

        StudentResponse response = studentService.register(request);

        assertNotNull(response);
        assertEquals("test@test.com", response.getEmail());
        verify(passwordEncoder, times(1)).encode("password123");
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    // TC-REG-02: Duplicate email
    @Test
    void testRegisterDuplicateEmail_ThrowsException() {
        StudentRegisterRequest request = buildValidRequest();
        request.setEmail("duplicate@test.com");

        when(studentRepository.existsByEmail("duplicate@test.com")).thenReturn(true);

        Exception exception = assertThrows(DuplicateResourceException.class,
                () -> studentService.register(request));
        assertEquals("Email is already registered", exception.getMessage());
        verify(studentRepository, never()).save(any(Student.class));
    }

    // TC-REG-03: Duplicate student ID
    @Test
    void testRegisterDuplicateStudentId_ThrowsException() {
        StudentRegisterRequest request = buildValidRequest();

        when(studentRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(studentRepository.existsByStudentId("STU-01")).thenReturn(true);

        Exception exception = assertThrows(DuplicateResourceException.class,
                () -> studentService.register(request));
        assertEquals("Student ID is already registered", exception.getMessage());
        verify(studentRepository, never()).save(any(Student.class));
    }

    // ---------------- Login ----------------

    // TC-LOG-01: Valid login
    @Test
    void testLoginSuccess() {
        StudentLoginRequest request = new StudentLoginRequest();
        request.setEmail("test@test.com");
        request.setPassword("password123");

        Student student = new Student();
        student.setId(1L);
        student.setEmail("test@test.com");
        student.setPassword("hashed_password");

        when(studentRepository.findByEmail("test@test.com")).thenReturn(Optional.of(student));
        when(passwordEncoder.matches("password123", "hashed_password")).thenReturn(true);

        StudentResponse response = studentService.login(request);

        assertNotNull(response);
        assertEquals("test@test.com", response.getEmail());
    }

    // TC-LOG-02: Wrong password
    @Test
    void testLoginInvalidPassword_ThrowsException() {
        StudentLoginRequest request = new StudentLoginRequest();
        request.setEmail("test@test.com");
        request.setPassword("wrong_password");

        Student student = new Student();
        student.setEmail("test@test.com");
        student.setPassword("hashed_password");

        when(studentRepository.findByEmail("test@test.com")).thenReturn(Optional.of(student));
        when(passwordEncoder.matches("wrong_password", "hashed_password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> studentService.login(request));
    }

    // TC-LOG-03: Unknown email
    @Test
    void testLoginUnknownEmail_ThrowsException() {
        StudentLoginRequest request = new StudentLoginRequest();
        request.setEmail("nobody@test.com");
        request.setPassword("whatever");

        when(studentRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> studentService.login(request));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}