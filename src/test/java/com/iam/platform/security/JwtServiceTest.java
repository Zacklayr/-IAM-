package com.iam.platform.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            "ThisIsATestSecretKeyForJwtTesting123456789";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 900000);
    }

    @Test
    void shouldGenerateValidToken() {
        String token = jwtService.generateToken("student");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void shouldExtractUsername() {
        String token = jwtService.generateToken("student");

        assertEquals("student", jwtService.extractUsername(token));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(jwtService.isTokenValid("invalid.token.value"));
    }

    @Test
    void shouldRejectTokenSignedWithAnotherKey() {
        SecretKey anotherKey = Keys.hmacShaKeyFor(
                "AnotherTestSecretKeyForJwtTesting123456789"
                        .getBytes(StandardCharsets.UTF_8)
        );

        String token = Jwts.builder()
                .subject("student")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(anotherKey)
                .compact();

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void shouldRejectExpiredToken() {
        Date now = new Date();

        String token = Jwts.builder()
                .subject("student")
                .issuedAt(new Date(now.getTime() - 120000))
                .expiration(new Date(now.getTime() - 60000))
                .signWith(Keys.hmacShaKeyFor(
                        SECRET.getBytes(StandardCharsets.UTF_8)
                ))
                .compact();

        assertFalse(jwtService.isTokenValid(token));
    }
}