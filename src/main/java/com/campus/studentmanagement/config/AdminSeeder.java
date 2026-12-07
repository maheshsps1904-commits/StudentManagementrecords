package com.campus.studentmanagement.config;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.entity.Role;
import com.campus.studentmanagement.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates the first admin account when there are no users yet. */
@Configuration
public class AdminSeeder {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    @Bean
    CommandLineRunner createFirstAdmin(AppUserRepository users, PasswordEncoder encoder,
                                       @Value("${app.admin.name:Administrator}") String name,
                                       @Value("${app.admin.email}") String email,
                                       @Value("${app.admin.password}") String password) {
        return args -> {
            if (users.count() > 0) return;

            AppUser admin = new AppUser();
            admin.setFullName(name);
            admin.setEmail(email.trim().toLowerCase());
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setApproved(true);
            users.save(admin);

            log.warn("First admin created: {} - sign in and change the password from application.properties right away.",
                    admin.getEmail());
        };
    }
}
