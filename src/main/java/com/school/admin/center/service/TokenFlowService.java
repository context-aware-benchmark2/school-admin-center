package com.school.admin.center.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenFlowService {

    private final Map<String, String> accessTokensByEmail = new ConcurrentHashMap<>();
    private final Map<Long, String> resetTokensByTeacherId = new ConcurrentHashMap<>();

    public TokenBundle issueLoginTokens(String email) {
        String sessionToken = UUID.randomUUID().toString();
        String accessToken = UUID.randomUUID().toString();
        accessTokensByEmail.put(email.trim().toLowerCase(), accessToken);
        return new TokenBundle(sessionToken, accessToken);
    }

    public boolean verifyAccessToken(String email, String providedToken) {
        if (email == null || providedToken == null) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String expectedToken = accessTokensByEmail.get(normalizedEmail);
        return providedToken.equals(expectedToken);
    }

    public String issueResetToken(Long teacherId) {
        String token = UUID.randomUUID().toString();
        resetTokensByTeacherId.put(teacherId, token);
        return token;
    }

    public boolean verifyResetToken(Long teacherId, String providedToken) {
        if (teacherId == null || providedToken == null) {
            return false;
        }
        String expectedToken = resetTokensByTeacherId.get(teacherId);
        return providedToken.equals(expectedToken);
    }

    public void consumeResetToken(Long teacherId) {
        if (teacherId != null) {
            resetTokensByTeacherId.remove(teacherId);
        }
    }

    public record TokenBundle(String sessionToken, String accessToken) {
    }
}
