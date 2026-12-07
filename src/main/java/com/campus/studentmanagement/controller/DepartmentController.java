package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.entity.Department;
import com.campus.studentmanagement.repository.DepartmentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentRepository departments;

    public DepartmentController(DepartmentRepository departments) {
        this.departments = departments;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("departmentList", departments.findAll(Sort.by("name")));
        model.addAttribute("newDepartment", new Department());
        return "departments/list";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("newDepartment") Department department,
                         BindingResult result, Model model, RedirectAttributes ra) {
        String code = department.getCode() == null ? "" : department.getCode().trim().toUpperCase();
        department.setCode(code);

        if (!code.isEmpty() && departments.findByCode(code).isPresent()) {
            result.rejectValue("code", "duplicate", "This code is already used");
        }
        if (department.getName() != null && departments.findByName(department.getName().trim()).isPresent()) {
            result.rejectValue("name", "duplicate", "This department already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("departmentList", departments.findAll(Sort.by("name")));
            model.addAttribute("openModal", true);
            return "departments/list";
        }

        department.setName(department.getName().trim());
        departments.save(department);
        ra.addFlashAttribute("success", department.getName() + " was added.");
        return "redirect:/departments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        departments.findById(id).ifPresentOrElse(d -> {
            if (!d.getStudents().isEmpty()) {
                ra.addFlashAttribute("error", d.getName() + " still has " + d.getStudents().size()
                        + " student(s). Move or delete them first.");
            } else {
                departments.delete(d);
                ra.addFlashAttribute("success", d.getName() + " was deleted.");
            }
        }, () -> ra.addFlashAttribute("error", "That department no longer exists."));
        return "redirect:/departments";
    }
}
