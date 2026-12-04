
package com.springspree.backend.service;

import com.springspree.backend.entity.IdAccessToken;
import com.springspree.backend.repository.IdAccessTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;

@Service
public class IdAccessService {

    private final IdAccessTokenRepository tokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public IdAccessService(IdAccessTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Transactional
    public String createToken(Long studentId) {

        // Remove previous access tokens for this student
        tokenRepository.deleteByStudentId(studentId);

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        IdAccessToken accessToken = new IdAccessToken(
                token,
                studentId,
                LocalDateTime.now().plusMinutes(15)
        );

        tokenRepository.save(accessToken);

        return token;
    }

    public boolean isValidToken(String token, Long studentId) {

        if (token == null || token.isBlank()) {
            return false;
        }

        IdAccessToken accessToken = tokenRepository
                .findByToken(token)
                .orElse(null);

        if (accessToken == null) {
            return false;
        }

        if (!accessToken.getStudentId().equals(studentId)) {
            return false;
        }

        if (LocalDateTime.now().isAfter(accessToken.getExpiryTime())) {
            tokenRepository.delete(accessToken);
            return false;
        }

        return true;
    }
}
