package com.iam.platform.security;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class TotpService {

    private final GoogleAuthenticator authenticator;

    public TotpService() {
        this.authenticator = new GoogleAuthenticator();
    }

    // Генерирует секретный ключ для пользователя
    public String generateSecret() {
        GoogleAuthenticatorKey key = authenticator.createCredentials();
        return key.getKey();
    }

    // Проверяет одноразовый код
    public boolean verifyCode(String secret, int code) {

        if (secret == null || secret.isBlank()) {
            return false;
        }

        if (code < 0 || code > 999999) {
            return false;
        }

        try {
            return authenticator.authorize(secret, code);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Создает ссылку для подключения приложения-аутентификатора
    public String generateOtpAuthUri(String username, String secret) {

        String issuer = "IAM Platform";

        String label = issuer + ":" + username;

        String encodedLabel = URLEncoder.encode(
                label, StandardCharsets.UTF_8
        );

        String encodedIssuer = URLEncoder.encode(
                issuer, StandardCharsets.UTF_8
        );

        return "otpauth://totp/" + encodedLabel
                + "?secret=" + secret
                + "&issuer=" + encodedIssuer
                + "&algorithm=SHA1&digits=6&period=30";
    }
}