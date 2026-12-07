package com.campus.studentmanagement.security;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository users;
    private final LoginAttemptService attempts;

    public AppUserDetailsService(AppUserRepository users, LoginAttemptService attempts) {
        this.users = users;
        this.attempts = attempts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("No such user"));

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .accountLocked(attempts.isBlocked(user.getEmail()))
                // Spring checks "credentials expired" only AFTER the password is correct, so an
                // unapproved account is reported to the real owner without revealing to strangers
                // that the email is registered.
                .credentialsExpired(!user.isApproved())
                .build();
    }
}
