package com.unitrack.admin;

import com.unitrack.config.AuthInterceptor;
import com.unitrack.course.CourseService;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.ResultService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Web pages: login, logout, dashboard, student list. */
@Controller
public class AdminController {

    private final AdminService adminService;
    private final StudentDataSource studentDataSource;
    private final CourseService courseService;
    private final ResultService resultService;

    public AdminController(AdminService adminService, StudentDataSource studentDataSource,
                           CourseService courseService, ResultService resultService) {
        this.adminService = adminService;
        this.studentDataSource = studentDataSource;
        this.courseService = courseService;
        this.resultService = resultService;
    }

    @GetMapping("/admin/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute(AuthInterceptor.SESSION_ADMIN) != null) {
            return "redirect:/admin/dashboard";
        }
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam(defaultValue = "") String username,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request, Model model) {
        try {
            Admin admin = adminService.login(username, password);
            request.changeSessionId();
            request.getSession(true).setAttribute(AuthInterceptor.SESSION_ADMIN, admin.getUsername());
            return "redirect:/admin/dashboard";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "admin-login";
        }
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        ra.addFlashAttribute("message", "You have been logged out.");
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalStudents", studentDataSource.findAll().size());
        model.addAttribute("totalCourses", courseService.count());
        model.addAttribute("totalEnrollments", studentDataSource.countEnrollments());
        model.addAttribute("totalResults", resultService.count());
        model.addAttribute("recentResults", resultService.recentRows());
        model.addAttribute("recentCourses", courseService.recent());
        return "admin-dashboard";
    }

    @GetMapping("/admin/students")
    public String students(Model model) {
        model.addAttribute("students", studentDataSource.findAll());
        return "manage-students";
    }
}
