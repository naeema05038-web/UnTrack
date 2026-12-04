package com.unitrack.admin;

import com.unitrack.config.AuthInterceptor;
import com.unitrack.dto.LoginRequest;
import com.unitrack.dto.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final AdminService adminService;
    private final StudentDataSource studentDataSource;

    public AdminApiController(AdminService adminService, StudentDataSource studentDataSource) {
        this.adminService = adminService;
        this.studentDataSource = studentDataSource;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        Admin admin = adminService.login(request.username(), request.password());
        http.getSession(true).setAttribute(AuthInterceptor.SESSION_ADMIN, admin.getUsername());
        return new LoginResponse("Login successful", admin.getUsername());
    }

    @GetMapping("/students")
    public List<StudentSummary> students() {
        return studentDataSource.findAll();
    }
}
