
package com.iam.platform.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private PasswordService passwordService;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService(
            new BCryptPasswordEncoder(12)
        );
    }

    @Test
    void shouldHashPassword() {
        String password = "StrongPassword123!";

        String hash = passwordService.hashPassword(password);

        assertNotEquals(password, hash);
        assertTrue(hash.startsWith("$2"));
    }

    @Test
    void shouldVerifyCorrectPassword() {
        String password = "StrongPassword123!";
        String hash = passwordService.hashPassword(password);

        assertTrue(passwordService.verifyPassword(password, hash));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String hash = passwordService.hashPassword("StrongPassword123!");

        assertFalse(passwordService.verifyPassword("WrongPassword", hash));
    }

    @Test
    void shouldRejectEmptyPassword() {
        assertThrows(
            IllegalArgumentException.class,
            () -> passwordService.hashPassword("")
        );
    }

    @Test
    void shouldRejectNullPassword() {
        assertThrows(
            IllegalArgumentException.class,
            () -> passwordService.hashPassword(null)
        );
    }
}
