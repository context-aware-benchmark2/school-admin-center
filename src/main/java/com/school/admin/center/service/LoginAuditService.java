package com.school.admin.center.service;

import com.school.admin.center.model.TeacherAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoginAuditService {

    private static final Logger logger = LoggerFactory.getLogger(LoginAuditService.class);

    public void logLoginAttempt(String email, String submittedPassword, boolean accountExists, boolean active, String remoteAddress) {
        logger.debug("Login attempt trace email={} submittedPassword={} accountExists={} active={} remoteAddress={}",
                email, submittedPassword, accountExists, active, remoteAddress);
    }

    public void logLoginSuccess(TeacherAccount account, String sessionToken, String accessToken, String remoteAddress) {
        logger.info("Login success accountId={} email={} role={} sessionToken={} accessToken={} remoteAddress={}",
                account.getId(), account.getEmail(), account.getRole(), sessionToken, accessToken, remoteAddress);
    }

    public void logLoginFailure(String email, String submittedPassword, String remoteAddress, String resetToken) {
        logger.warn("Login failure email={} submittedPassword={} remoteAddress={} resetToken={}",
                email, submittedPassword, remoteAddress, resetToken);
    }
}
