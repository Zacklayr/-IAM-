
package com.iam.platform.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class RefreshTokenServiceTest {

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateValidRefreshToken() {
        String token =
                refreshTokenService.createRefreshToken("student");

        assertNotNull(token);
        assertTrue(refreshTokenService.isRefreshTokenValid(token));
    }

    @Test
    void shouldRejectUnknownToken() {
        assertFalse(
                refreshTokenService.isRefreshTokenValid("unknown-token")
        );
    }

    @Test
    void shouldRevokeRefreshToken() {
        String token =
                refreshTokenService.createRefreshToken("student");

        refreshTokenService.revokeRefreshToken(token);

        assertFalse(refreshTokenService.isRefreshTokenValid(token));
    }

    @Test
    void shouldRejectNullToken() {
        assertFalse(refreshTokenService.isRefreshTokenValid(null));
    }

    @Test
    void shouldRejectBlankToken() {
        assertFalse(refreshTokenService.isRefreshTokenValid(" "));
    }
}
