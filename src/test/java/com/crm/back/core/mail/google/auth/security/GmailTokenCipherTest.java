package com.crm.back.core.mail.google.auth.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;

class GmailTokenCipherTest {

    private final GmailOAuthProperties properties = new GmailOAuthProperties(
            "client-id",
            "client-secret",
            "http://localhost:8080/api/mail/google/oauth/callback",
            "test-encryption-key-that-is-at-least-32-characters",
            "openid,https://www.googleapis.com/auth/userinfo.email,https://www.googleapis.com/auth/gmail.send",
            600
    );

    private final GmailTokenCipher cipher = new GmailTokenCipher(properties);

    @Test
    void encryptsAndDecryptsToken() {
        String encrypted = cipher.encrypt("refresh-token-value");

        assertNotEquals("refresh-token-value", encrypted);
        assertEquals("refresh-token-value", cipher.decrypt(encrypted));
    }

    @Test
    void usesRandomIvForEveryEncryption() {
        String first = cipher.encrypt("same-token");
        String second = cipher.encrypt("same-token");

        assertNotEquals(first, second);
    }

    @Test
    void rejectsTamperedCiphertext() {
        String encrypted = cipher.encrypt("refresh-token-value");
        char replacement = encrypted.endsWith("A") ? 'B' : 'A';
        String tampered = encrypted.substring(0, encrypted.length() - 1) + replacement;

        assertThrows(IllegalStateException.class, () -> cipher.decrypt(tampered));
    }
}
