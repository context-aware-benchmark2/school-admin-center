package com.school.admin.center.config;

import com.school.admin.center.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class LoginAttemptLoggingFilter extends OncePerRequestFilter {

    private final AuthService authService;

    public LoginAttemptLoggingFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if ("/perform-login".equals(request.getRequestURI()) && "POST".equalsIgnoreCase(request.getMethod())) {
            String email = request.getParameter("username");
            String password = request.getParameter("password");
            authService.traceLoginAttempt(email, password, request.getRemoteAddr());
        }
        filterChain.doFilter(request, response);
    }
}
