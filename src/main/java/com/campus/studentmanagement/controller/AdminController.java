package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.entity.Role;
import com.campus.studentmanagement.repository.AppUserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.function.Consumer;

/** Admin-only: approve, disable, promote and delete accounts. Protected by SecurityConfig (/admin/**). */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    public String overview(Model model, Principal principal) {
        model.addAttribute("accounts", users.findAllByOrderByCreatedAtDesc());
        model.addAttribute("totalUsers", users.count());
        model.addAttribute("pendingCount", users.countByApproved(false));
        model.addAttribute("adminCount", users.countByRole(Role.ADMIN));
        model.addAttribute("currentEmail", principal.getName());
        return "admin/index";
    }

    @PostMapping("/users/{id}/approve")
    public String approve(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        return change(id, principal, ra, u -> u.setApproved(true), " was approved.");
    }

    @PostMapping("/users/{id}/disable")
    public String disable(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        return change(id, principal, ra, u -> u.setApproved(false), " was disabled and signed out.");
    }

    @PostMapping("/users/{id}/role")
    public String role(@PathVariable Long id, @RequestParam String role, Principal principal, RedirectAttributes ra) {
        Role newRole;
        try {
            newRole = Role.valueOf(role);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", "Unknown role.");
            return "redirect:/admin";
        }
        return change(id, principal, ra, u -> u.setRole(newRole),
                newRole == Role.ADMIN ? " is now an admin." : " is now staff.");
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        AppUser user = users.findById(id).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("error", "That account no longer exists.");
        } else if (isSelf(user, principal)) {
            ra.addFlashAttribute("error", "You can't delete your own account.");
        } else {
            users.delete(user);
            ra.addFlashAttribute("success", user.getFullName() + " was deleted.");
        }
        return "redirect:/admin";
    }

    private String change(Long id, Principal principal, RedirectAttributes ra,
                          Consumer<AppUser> action, String message) {
        AppUser user = users.findById(id).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("error", "That account no longer exists.");
        } else if (isSelf(user, principal)) {
            ra.addFlashAttribute("error", "You can't change your own account here.");
        } else {
            action.accept(user);
            users.save(user);
            ra.addFlashAttribute("success", user.getFullName() + message);
        }
        return "redirect:/admin";
    }

    private boolean isSelf(AppUser user, Principal principal) {
        return user.getEmail().equalsIgnoreCase(principal.getName());
    }
}
