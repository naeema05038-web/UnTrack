package com.unitrack.result;

import com.unitrack.admin.StudentDataSource;
import com.unitrack.course.CourseService;
import com.unitrack.dto.ResultRequest;
import com.unitrack.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Web page for entering and updating results (one page: form on the left, table on the right). */
@Controller
public class ResultController {

    private final ResultService resultService;
    private final CourseService courseService;
    private final StudentDataSource studentDataSource;

    public ResultController(ResultService resultService, CourseService courseService,
                            StudentDataSource studentDataSource) {
        this.resultService = resultService;
        this.courseService = courseService;
        this.studentDataSource = studentDataSource;
    }

    @GetMapping("/admin/results")
    public String page(@RequestParam(required = false) Long edit, Model model, RedirectAttributes ra) {
        ResultRequest form = new ResultRequest();
        if (edit != null) {
            try {
                Result r = resultService.getById(edit);
                form = new ResultRequest(r.getStudentId(), r.getCourseId(), r.getMarks());
                model.addAttribute("editId", edit);
            } catch (BusinessException ex) {
                ra.addFlashAttribute("error", ex.getMessage());
                return "redirect:/admin/results";
            }
        }
        model.addAttribute("form", form);
        fillLists(model);
        return "manage-results";
    }

    @PostMapping("/admin/results")
    public String create(@Valid @ModelAttribute("form") ResultRequest form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                resultService.create(form);
                ra.addFlashAttribute("success", "Result saved.");
                return "redirect:/admin/results";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        fillLists(model);
        return "manage-results";
    }

    @PostMapping("/admin/results/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ResultRequest form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                resultService.updateMarks(id, form.getMarks());
                ra.addFlashAttribute("success", "Marks updated.");
                return "redirect:/admin/results";
            } catch (BusinessException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        model.addAttribute("editId", id);
        fillLists(model);
        return "manage-results";
    }

    private void fillLists(Model model) {
        model.addAttribute("students", studentDataSource.findAll());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("rows", resultService.allRows());
    }
}
