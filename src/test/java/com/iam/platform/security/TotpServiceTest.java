package com.iam.platform.security;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TotpServiceTest {

    private final TotpService totpService = new TotpService();

    private final GoogleAuthenticator authenticator =
            new GoogleAuthenticator();

    @Test
    void shouldGenerateSecret() {
        String secret = totpService.generateSecret();

        assertNotNull(secret);
        assertFalse(secret.isBlank());
    }

    @Test
    void shouldVerifyCorrectCode() {
        String secret = totpService.generateSecret();

        int code = authenticator.getTotpPassword(secret);

        assertTrue(totpService.verifyCode(secret, code));
    }

    @Test
    void shouldRejectInvalidCode() {
        String secret = totpService.generateSecret();

        assertFalse(totpService.verifyCode(secret, -1));
        assertFalse(totpService.verifyCode(secret, 1000000));
    }

    @Test
    void shouldRejectEmptySecret() {
        assertFalse(totpService.verifyCode(null, 123456));
        assertFalse(totpService.verifyCode("", 123456));
    }

    @Test
    void shouldGenerateOtpAuthUri() {
        String secret = totpService.generateSecret();

        String uri = totpService.generateOtpAuthUri(
                "student", secret
        );

        assertTrue(uri.startsWith("otpauth://totp/"));
        assertTrue(uri.contains("secret=" + secret));
        assertTrue(uri.contains("issuer="));
    }
}