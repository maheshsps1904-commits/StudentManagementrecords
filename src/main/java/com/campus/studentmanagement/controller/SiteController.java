package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.entity.ContactMessage;
import com.campus.studentmanagement.repository.ContactMessageRepository;
import com.campus.studentmanagement.repository.DepartmentRepository;
import com.campus.studentmanagement.repository.StudentRepository;
import com.campus.studentmanagement.service.ContactMailService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Public pages: Home, course, Admission, Contact us. */
@Controller
public class SiteController {

    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final ContactMessageRepository messages;
    private final ContactMailService mailService;

    public SiteController(StudentRepository students, DepartmentRepository departments,
                          ContactMessageRepository messages, ContactMailService mailService) {
        this.students = students;
        this.departments = departments;
        this.messages = messages;
        this.mailService = mailService;
    }

    /** Only these form fields can be set by a visitor. */
    @InitBinder("contactForm")
    void restrictFields(WebDataBinder binder) {
        binder.setAllowedFields("name", "email", "phone", "subject", "message");
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("studentCount", students.count());
        model.addAttribute("departmentCount", departments.count());
        return "home";
    }

    @GetMapping("/course")
    public String course() {
        return "course";
    }

    @GetMapping("/admission")
    public String admission() {
        return "admission";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactMessage());
        }
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("contactForm") ContactMessage form,
                                BindingResult result,
                                @RequestParam(required = false) String website, // hidden spam trap
                                RedirectAttributes ra) {
        String thanks = "Thank you! Your message has been received and our team will get back to you.";

        if (website != null && !website.isBlank()) {   // a bot filled the hidden field
            ra.addFlashAttribute("success", thanks);
            return "redirect:/contact";
        }
        if (result.hasErrors()) {
            return "contact";
        }

        form.setPhone(form.getPhone() == null ? "" : form.getPhone().trim());
        form.setEmailSent(mailService.send(form));
        messages.save(form);

        ra.addFlashAttribute("success", thanks);
        return "redirect:/contact";
    }
}
