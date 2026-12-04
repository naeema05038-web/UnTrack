package com.unitrack.enrollment;

import com.unitrack.student.StudentPageController;
import com.unitrack.dto.StudentResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class StudentCourseController {
    private final EnrollmentService enrollmentService;

    public StudentCourseController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public String listCourses(HttpSession session, Model model) {
        StudentResponse student = (StudentResponse) session.getAttribute(StudentPageController.SESSION_STUDENT);
        if (student == null) return "redirect:/login";

        model.addAttribute("courses", enrollmentService.getAllCourses());
        model.addAttribute("student", student);
        return "courses";
    }

    @PostMapping("/enroll/{courseId}")
    public String enroll(@PathVariable Long courseId, HttpSession session, RedirectAttributes redirect) {
        StudentResponse student = (StudentResponse) session.getAttribute(StudentPageController.SESSION_STUDENT);
        if (student == null) return "redirect:/login";

        try {
            enrollmentService.enrollStudent(student.getId(), courseId);
            redirect.addFlashAttribute("successMessage", "Successfully enrolled!");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/courses";
    }

    @GetMapping("/my-courses")
    public String myCourses(HttpSession session, Model model) {
        StudentResponse student = (StudentResponse) session.getAttribute(StudentPageController.SESSION_STUDENT);
        if (student == null) return "redirect:/login";

        model.addAttribute("enrollments", enrollmentService.getMyCourses(student.getId()));
        model.addAttribute("student", student);
        return "my-courses";
    }
}
