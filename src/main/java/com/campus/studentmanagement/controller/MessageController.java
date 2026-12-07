package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.repository.ContactMessageRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Staff view of messages sent through the Contact us form. */
@Controller
@RequestMapping("/messages")
public class MessageController {

    private final ContactMessageRepository messages;

    public MessageController(ContactMessageRepository messages) {
        this.messages = messages;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("messageList", messages.findAllByOrderByCreatedAtDesc());
        return "messages/list";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (messages.existsById(id)) {
            messages.deleteById(id);
            ra.addFlashAttribute("success", "Message deleted.");
        } else {
            ra.addFlashAttribute("error", "That message no longer exists.");
        }
        return "redirect:/messages";
    }
}
