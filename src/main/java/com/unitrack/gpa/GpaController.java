package com.unitrack.gpa;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.dto.GpaResponse;
import com.unitrack.exception.BusinessException;
import com.unitrack.result.ResultService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GpaController {

    private final GpaService gpaService;
    private final ResultService resultService;
    private final StudentDataSource studentDataSource;

    public GpaController(GpaService gpaService, ResultService resultService, StudentDataSource studentDataSource) {
        this.gpaService = gpaService;
        this.resultService = resultService;
        this.studentDataSource = studentDataSource;
    }

    @GetMapping("/admin/gpa")
    public String page(@RequestParam(required = false) Long studentId, Model model) {
        model.addAttribute("students", studentDataSource.findAll());
        model.addAttribute("selectedId", studentId);
        if (studentId != null) {
            try {
                GpaResponse gpa = gpaService.gpa(studentId);
                GpaResponse cgpa = gpaService.cgpa(studentId);
                model.addAttribute("student", studentDataSource.findById(studentId).orElse(null));
                model.addAttribute("gpa", gpa.value());
                model.addAttribute("cgpa", cgpa.value());
                model.addAttribute("gpaCredits", gpa.totalCredits());
                model.addAttribute("cgpaCredits", cgpa.totalCredits());
                model.addAttribute("rows", resultService.rowsForStudent(studentId));
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        return "gpa-result";
    }
}
