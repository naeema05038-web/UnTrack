package com.unitrack.student;

import com.unitrack.dto.StudentLoginRequest;
import com.unitrack.dto.StudentRegisterRequest;
import com.unitrack.exception.DuplicateResourceException;
import com.unitrack.exception.InvalidCredentialsException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentPageController {
    public static final String SESSION_STUDENT = "loggedInStudent";

    private final StudentService studentService;

    public StudentPageController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    // ---------- Register ----------
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new StudentRegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") StudentRegisterRequest request, BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            studentService.register(request);
            redirect.addFlashAttribute("successMessage", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    // ---------- Login ----------
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("form", new StudentLoginRequest());
        return "student-login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") StudentLoginRequest request, BindingResult result, jakarta.servlet.http.HttpSession session, Model model) {
        if (result.hasErrors()) {
            return "student-login";
        }
        try {
            var student = studentService.login(request);
            session.setAttribute(SESSION_STUDENT, student);
            return "redirect:/dashboard";
        } catch (InvalidCredentialsException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "student-login";
        }
    }

    // ---------- Logout ----------
    @GetMapping("/logout")
    public String logout(jakarta.servlet.http.HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("successMessage", "You have been logged out.");
        return "redirect:/login";
    }

    // ---------- Dashboard ----------
    @GetMapping("/dashboard")
    public String dashboard(jakarta.servlet.http.HttpSession session, Model model) {
        Object student = session.getAttribute(SESSION_STUDENT);
        if (student == null) {
            return "redirect:/login";
        }
        model.addAttribute("student", student);
        return "student-dashboard";
    }
}
