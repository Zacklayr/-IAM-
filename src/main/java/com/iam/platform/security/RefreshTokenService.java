
package com.iam.platform.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final long expiration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository repository,
            @Value("${jwt.refresh-expiration:604800000}") long expiration) {
        this.repository = repository;
        this.expiration = expiration;
    }

    @Transactional
    public String createRefreshToken(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(UUID.randomUUID());
        refreshToken.setUsername(username);
        refreshToken.setTokenHash(hashToken(token));
        refreshToken.setExpiresAt(Instant.now().plusMillis(expiration));
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setRevoked(false);

        repository.save(refreshToken);

        return token;
    }

    @Transactional(readOnly = true)
    public boolean isRefreshTokenValid(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        return repository.findByTokenHash(hashToken(token))
                .map(savedToken ->
                        !savedToken.isRevoked()
                        && savedToken.getExpiresAt().isAfter(Instant.now()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public String getUsername(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Refresh token cannot be empty");
        }

        return repository.findByTokenHash(hashToken(token))
                .filter(savedToken -> !savedToken.isRevoked())
                .filter(savedToken -> savedToken.getExpiresAt().isAfter(Instant.now()))
                .map(RefreshToken::getUsername)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid"));
    }

    @Transactional
    public void revokeRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }

        repository.findByTokenHash(hashToken(token))
                .ifPresent(savedToken -> {
                    savedToken.setRevoked(true);
                    repository.save(savedToken);
                });
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash token", e);
        }
    }
}
