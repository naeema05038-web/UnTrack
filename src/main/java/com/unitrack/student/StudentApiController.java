package com.unitrack.student;

import com.unitrack.dto.StudentLoginRequest;
import com.unitrack.dto.StudentRegisterRequest;
import com.unitrack.dto.StudentResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentApiController {
    private final StudentService studentService;

    public StudentApiController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> register(@Valid @RequestBody StudentRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<StudentResponse> login(@Valid @RequestBody StudentLoginRequest request, HttpSession session) {
        StudentResponse student = studentService.login(request);
        session.setAttribute(StudentPageController.SESSION_STUDENT, student);
        return ResponseEntity.ok(student);
    }
}
