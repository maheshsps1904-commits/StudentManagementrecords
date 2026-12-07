package com.campus.studentmanagement.security;

import com.campus.studentmanagement.entity.AppUser;
import com.campus.studentmanagement.repository.AppUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Runs on every request of a signed-in user so that an admin's decision applies at once:
 * a disabled or deleted account is signed out, and a changed role takes effect immediately.
 */
public class ApprovalCheckFilter extends OncePerRequestFilter {

    private final AppUserRepository users;

    public ApprovalCheckFilter(AppUserRepository users) {
        this.users = users;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Optional<AppUser> user = users.findByEmailIgnoreCase(auth.getName());

            if (user.isEmpty() || !user.get().isApproved()) {
                new SecurityContextLogoutHandler().logout(request, response, auth);
                response.sendRedirect(request.getContextPath() + "/login?pending");
                return;
            }

            String expected = "ROLE_" + user.get().getRole().name();
            boolean sameRole = auth.getAuthorities().size() == 1
                    && auth.getAuthorities().iterator().next().getAuthority().equals(expected);
            if (!sameRole) {
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(auth.getPrincipal(), auth.getCredentials(),
                                List.of(new SimpleGrantedAuthority(expected))));
            }
        }
        chain.doFilter(request, response);
    }
}
