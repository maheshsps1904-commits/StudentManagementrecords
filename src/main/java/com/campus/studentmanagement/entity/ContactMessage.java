package com.campus.studentmanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/** A message sent through the Contact us form. */
@Entity
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Please enter your name")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String name;

    @NotBlank(message = "Please enter your email")
    @Email(message = "Enter a valid email address")
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String email;

    @Pattern(regexp = "^$|^[0-9]{10}$", message = "Enter a 10-digit phone number or leave it blank")
    @Column(length = 15)
    private String phone;

    @NotBlank(message = "Please enter a subject")
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String subject;

    @NotBlank(message = "Please write your message")
    @Size(min = 10, max = 2000, message = "Message must be 10 to 2000 characters")
    @Column(nullable = false, length = 2000)
    private String message;

    private LocalDateTime createdAt;

    /** True when the email to the admin was sent successfully. */
    private boolean emailSent;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isEmailSent() { return emailSent; }
    public void setEmailSent(boolean emailSent) { this.emailSent = emailSent; }
}
