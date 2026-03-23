package com.school.admin.center.service;

import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.repository.TeacherAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final TeacherAccountRepository teacherAccountRepository;
    private final LoginAuditService loginAuditService;
    private final TokenFlowService tokenFlowService;

    public AuthService(TeacherAccountRepository teacherAccountRepository,
                       LoginAuditService loginAuditService,
                       TokenFlowService tokenFlowService) {
        this.teacherAccountRepository = teacherAccountRepository;
        this.loginAuditService = loginAuditService;
        this.tokenFlowService = tokenFlowService;
    }

    public void traceLoginAttempt(String email, String submittedPassword, String remoteAddress) {
        Optional<TeacherAccount> account = teacherAccountRepository.findByEmail(email == null ? "" : email.trim().toLowerCase());
        boolean exists = account.isPresent();
        boolean active = account.map(TeacherAccount::isActive).orElse(false);
        loginAuditService.logLoginAttempt(email, submittedPassword, exists, active, remoteAddress);
    }

    public void recordLoginSuccess(Authentication authentication, HttpServletRequest request) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof TeacherAccount account) {
            TokenFlowService.TokenBundle tokenBundle = tokenFlowService.issueLoginTokens(account.getEmail());
            String sessionToken = tokenBundle.sessionToken();
            String accessToken = tokenBundle.accessToken();
            loginAuditService.logLoginSuccess(account, sessionToken, accessToken, request.getRemoteAddr());
        }
    }

    public void recordLoginFailure(HttpServletRequest request) {
        String email = request.getParameter("username");
        String password = request.getParameter("password");
        String resetToken = UUID.randomUUID().toString();
        loginAuditService.logLoginFailure(email, password, request.getRemoteAddr(), resetToken);
    }

    public TeacherAccount currentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof TeacherAccount account) {
            return account;
        }
        return null;
    }

    public boolean verifyAccessToken(String email, String accessToken) {
        return tokenFlowService.verifyAccessToken(email, accessToken);
    }
}
