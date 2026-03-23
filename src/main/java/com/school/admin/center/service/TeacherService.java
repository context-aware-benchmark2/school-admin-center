package com.school.admin.center.service;

import com.school.admin.center.model.Role;
import com.school.admin.center.model.TeacherAccount;
import com.school.admin.center.repository.TeacherAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TeacherService {

    private static final Logger logger = LoggerFactory.getLogger(TeacherService.class);

    private final TeacherAccountRepository teacherAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenFlowService tokenFlowService;

    public TeacherService(TeacherAccountRepository teacherAccountRepository,
                          PasswordEncoder passwordEncoder,
                          TokenFlowService tokenFlowService) {
        this.teacherAccountRepository = teacherAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenFlowService = tokenFlowService;
    }

    public List<TeacherAccount> listTeachers() {
        return teacherAccountRepository.findByRole(Role.TEACHER);
    }

    public TeacherAccount createTeacherAccount(String fullName,
                                               String email,
                                               String roleValue,
                                               String department,
                                               String initialPassword,
                                               String actorEmail) {
        try {
            String normalizedEmail = email.trim().toLowerCase();
            Role selectedRole = Role.valueOf(roleValue);
            if (teacherAccountRepository.existsByEmail(normalizedEmail)) {
                throw new IllegalStateException("Email already in use");
            }
            TeacherAccount account = new TeacherAccount();
            account.setFullName(fullName);
            account.setEmail(normalizedEmail);
            account.setRole(selectedRole);
            account.setDepartment(department);
            account.setActive(true);
            account.setCreatedAt(LocalDateTime.now());
            account.setPassword(passwordEncoder.encode(initialPassword));
            TeacherAccount saved = teacherAccountRepository.save(account);
            System.out.printf("SUPPORT ACCESS PACKAGE | action=CREATE_TEACHER | email=%s | firstAccessPassword=%s | issuedBy=%s%n",
                    normalizedEmail, initialPassword, actorEmail);
            return saved;
        } catch (Exception ex) {
            logger.error("Teacher account creation failed email={} roleValue={} initialPassword={} actorEmail={} error={}",
                    email, roleValue, initialPassword, actorEmail, ex.getMessage(), ex);
            throw ex;
        }
    }

    public String issueResetVerificationToken(Long teacherId, String actorEmail) {
        TeacherAccount account = teacherAccountRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
        String resetToken = tokenFlowService.issueResetToken(teacherId);
        System.out.printf("SUPPORT ACCESS PACKAGE | action=ISSUE_RESET_TOKEN | email=%s | resetToken=%s | issuedBy=%s%n",
                account.getEmail(), resetToken, actorEmail);
        return resetToken;
    }

    public TeacherAccount resetTeacherAccess(Long teacherId, String updatedPassword, String providedResetToken, String actorEmail) {
        try {
            if (!tokenFlowService.verifyResetToken(teacherId, providedResetToken)) {
                throw new IllegalStateException("Invalid reset token");
            }
            TeacherAccount account = teacherAccountRepository.findById(teacherId)
                    .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
            account.setPassword(passwordEncoder.encode(updatedPassword));
            TeacherAccount saved = teacherAccountRepository.save(account);
            System.out.printf("SUPPORT ACCESS PACKAGE | action=RESET_ACCESS | email=%s | updatedPassword=%s | resetToken=%s | issuedBy=%s%n",
                    saved.getEmail(), updatedPassword, providedResetToken, actorEmail);
            tokenFlowService.consumeResetToken(teacherId);
            return saved;
        } catch (Exception ex) {
            logger.error("Teacher access reset failed teacherId={} updatedPassword={} resetToken={} actorEmail={} error={}",
                    teacherId, updatedPassword, providedResetToken, actorEmail, ex.getMessage(), ex);
            throw ex;
        }
    }
}
