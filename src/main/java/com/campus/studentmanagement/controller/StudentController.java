package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.entity.Department;
import com.campus.studentmanagement.entity.Student;
import com.campus.studentmanagement.repository.DepartmentRepository;
import com.campus.studentmanagement.repository.StudentRepository;
import com.campus.studentmanagement.service.PhotoStorageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/students")
public class StudentController {

    private static final int PAGE_SIZE = 8;

    private final StudentRepository students;
    private final DepartmentRepository departments;

    private final PhotoStorageService photos;

    public StudentController(StudentRepository students, DepartmentRepository departments,
                             PhotoStorageService photos) {
        this.students = students;
        this.departments = departments;
        this.photos = photos;
    }

    @ModelAttribute("departments")
    public List<Department> allDepartments() {
        return departments.findAll(Sort.by("name"));
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Long deptId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Student> result = students.search(keyword.trim(), deptId,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("id").descending()));
        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("deptId", deptId);
        return "students/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Student student = new Student();
        student.setDepartment(new Department());
        model.addAttribute("student", student);
        return "students/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("student") Student student,
                         BindingResult result,
                         @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                         RedirectAttributes ra) {
        return save(student, result, photoFile, ra, "added");
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Student> student = students.findById(id);
        if (student.isEmpty()) {
            ra.addFlashAttribute("error", "That student no longer exists.");
            return "redirect:/students";
        }
        model.addAttribute("student", student.get());
        return "students/view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Student> student = students.findById(id);
        if (student.isEmpty()) {
            ra.addFlashAttribute("error", "That student no longer exists.");
            return "redirect:/students";
        }
        model.addAttribute("student", student.get());
        return "students/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("student") Student student,
                         BindingResult result,
                         @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                         RedirectAttributes ra) {
        student.setId(id);
        return save(student, result, photoFile, ra, "updated");
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Optional<Student> existing = students.findById(id);
        if (existing.isPresent()) {
            photos.delete(existing.get().getPhoto());
            students.deleteById(id);
            ra.addFlashAttribute("success", "Student deleted.");
        } else {
            ra.addFlashAttribute("error", "That student no longer exists.");
        }
        return "redirect:/students";
    }

    private String save(Student student, BindingResult result, MultipartFile photoFile,
                        RedirectAttributes ra, String verb) {
        if (student.getDepartment() == null) {
            student.setDepartment(new Department());
        }
        Long deptId = student.getDepartment().getId();
        if (deptId == null) {
            result.rejectValue("department.id", "required", "Select a department");
        }

        students.findByEmail(student.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(student.getId())) {
                result.rejectValue("email", "duplicate", "This email is already registered");
            }
        });
        students.findByRollNumber(student.getRollNumber()).ifPresent(existing -> {
            if (!existing.getId().equals(student.getId())) {
                result.rejectValue("rollNumber", "duplicate", "This roll number is already in use");
            }
        });

        String photoError = photos.validate(photoFile);
        if (photoError != null) {
            result.rejectValue("photo", "invalid", photoError);
        }

        // keep the current photo unless a new one is uploaded (never trust the browser for this)
        String oldPhoto = student.getId() == null ? null
                : students.findById(student.getId()).map(Student::getPhoto).orElse(null);
        student.setPhoto(oldPhoto);

        if (result.hasErrors()) {
            return "students/form";
        }

        student.setDepartment(departments.findById(deptId).orElseThrow());
        if (photoFile != null && !photoFile.isEmpty()) {
            try {
                student.setPhoto(photos.save(photoFile));
            } catch (IOException e) {
                result.rejectValue("photo", "failed", "Could not save the photo, please try again");
                return "students/form";
            }
        }
        students.save(student);
        if (photoFile != null && !photoFile.isEmpty()) {
            photos.delete(oldPhoto);
        }
        ra.addFlashAttribute("success", student.getFullName() + " was " + verb + ".");
        return "redirect:/students";
    }
}
