package com.unitrack.course;

import com.unitrack.dto.CourseRequest;
import com.unitrack.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Web pages for Course CRUD. */
@Controller
@RequestMapping("/admin/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("courses", courseService.search(q));
        model.addAttribute("q", q == null ? "" : q);
        return "manage-courses";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("courseRequest", new CourseRequest());
        return "add-course";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("courseRequest") CourseRequest request, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "add-course";
        }
        try {
            courseService.create(request);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "add-course";
        }
        ra.addFlashAttribute("success", "Course added successfully.");
        return "redirect:/admin/courses";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Course c = courseService.getById(id);
            model.addAttribute("courseRequest",
                    new CourseRequest(c.getCourseCode(), c.getCourseName(), c.getCredit(), c.getCapacity()));
            model.addAttribute("courseId", id);
            return "edit-course";
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/courses";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("courseRequest") CourseRequest request,
                         BindingResult result, Model model, RedirectAttributes ra) {
        model.addAttribute("courseId", id);
        if (result.hasErrors()) {
            return "edit-course";
        }
        try {
            courseService.update(id, request);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "edit-course";
        }
        ra.addFlashAttribute("success", "Course updated successfully.");
        return "redirect:/admin/courses";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            courseService.delete(id);
            ra.addFlashAttribute("success", "Course deleted.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/courses";
    }
}
