package com.campus.studentmanagement.service;

import com.campus.studentmanagement.config.SiteProperties;
import com.campus.studentmanagement.entity.ContactMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Emails a Contact us message to the admin address. */
@Service
public class ContactMailService {

    private static final Logger log = LoggerFactory.getLogger(ContactMailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final SiteProperties site;

    @Value("${spring.mail.username:}")
    private String from;

    public ContactMailService(ObjectProvider<JavaMailSender> mailSender, SiteProperties site) {
        this.mailSender = mailSender;
        this.site = site;
    }

    /** @return true if the email was handed to the mail server, false otherwise (the reason is logged). */
    public boolean send(ContactMessage m) {
        JavaMailSender sender = mailSender.getIfAvailable();
        String to = site.getAdminEmail();
        if (sender == null || to == null || to.isBlank()) {
            log.warn("Contact email not sent: mail server or college.admin-email is not configured.");
            return false;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            if (from != null && !from.isBlank()) mail.setFrom(from);
            mail.setTo(to);
            mail.setReplyTo(m.getEmail());
            mail.setSubject("[Website enquiry] " + m.getSubject());
            mail.setText("""
                    New message from the Contact us form

                    Name:  %s
                    Email: %s
                    Phone: %s

                    Message:
                    %s
                    """.formatted(
                    m.getName(),
                    m.getEmail(),
                    (m.getPhone() == null || m.getPhone().isBlank()) ? "not given" : m.getPhone(),
                    m.getMessage()));
            sender.send(mail);
            return true;
        } catch (Exception e) {
            log.error("Could not send the contact email to {}", to, e);
            return false;
        }
    }
}
