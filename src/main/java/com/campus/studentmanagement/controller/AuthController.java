package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.entity.Role;
import com.campus.studentmanagement.repository.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult result,
                           @RequestParam(required = false) String website, // hidden spam trap
                           RedirectAttributes ra) {
        if (website != null && !website.isBlank()) {
            return "redirect:/register/pending";
        }

        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase();

        if (!result.hasFieldErrors("email") && users.existsByEmailIgnoreCase(email)) {
            result.rejectValue("email", "duplicate", "An account with this email already exists");
        }
        if (!result.hasFieldErrors("confirmPassword") && !result.hasFieldErrors("password")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (result.hasErrors()) {
            form.setPassword(null);
            form.setConfirmPassword(null);
            return "register";
        }

        AppUser user = new AppUser();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(form.getPassword()));
        user.setRole(Role.STAFF);
        user.setApproved(false);   // an admin must approve it first
        users.save(user);

        ra.addFlashAttribute("registeredName", user.getFullName());
        ra.addFlashAttribute("registeredEmail", user.getEmail());
        return "redirect:/register/pending";
    }

    @GetMapping("/register/pending")
    public String pending() {
        return "register-pending";
    }
}
