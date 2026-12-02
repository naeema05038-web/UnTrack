package com.unitrack.student;

import com.unitrack.dto.StudentLoginRequest;
import com.unitrack.dto.StudentRegisterRequest;
import com.unitrack.dto.StudentResponse;
import com.unitrack.exception.DuplicateResourceException;
import com.unitrack.exception.InvalidCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public StudentResponse register(StudentRegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String studentId = request.getStudentId().trim();

        if (studentRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        if (studentRepository.existsByStudentId(studentId)) {
            throw new DuplicateResourceException("Student ID is already registered");
        }

        Student student = new Student();
        student.setStudentId(studentId);
        student.setName(request.getName().trim());
        student.setEmail(email);
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setDepartment(request.getDepartment().trim());
        student.setBatch(request.getBatch().trim());

        return response(studentRepository.save(student));
    }

    public StudentResponse login(StudentLoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        return response(student);
    }

    private StudentResponse response(Student s) {
        return new StudentResponse(s.getId(), s.getStudentId(), s.getName(),
                s.getEmail(), s.getDepartment(), s.getBatch());
    }
}
