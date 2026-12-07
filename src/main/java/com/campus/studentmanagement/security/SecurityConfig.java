package com.campus.studentmanagement.security;

import com.campus.studentmanagement.repository.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, AppUserRepository users) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // public website
                .requestMatchers("/", "/course", "/admission", "/contact",
                        "/login", "/register", "/error",
                        "/css/**", "/js/**", "/images/**").permitAll()
                // admin only
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // everything else (students, departments, messages, dashboard) needs a sign-in
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard", false)
                .failureHandler(this::onLoginFailure)
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"))
            .addFilterAfter(new ApprovalCheckFilter(users), SecurityContextHolderFilter.class);

        return http.build();
    }

    private void onLoginFailure(HttpServletRequest request, HttpServletResponse response,
                                AuthenticationException ex) throws IOException {
        boolean notActive = ex instanceof CredentialsExpiredException || ex instanceof DisabledException;
        response.sendRedirect(request.getContextPath() + (notActive ? "/login?pending" : "/login?error"));
    }
}
