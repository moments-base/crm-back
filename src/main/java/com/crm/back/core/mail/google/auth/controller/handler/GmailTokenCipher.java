package com.crm.back.core.mail.google.auth.controller.handler;

import com.crm.back.core.mail.google.auth.config.GmailOAuthProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class GmailTokenCipher {

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final byte FORMAT_VERSION = 1;

    private final GmailOAuthProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public GmailTokenCipher(GmailOAuthProperties properties) {
        this.properties = properties;
    }

    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException("암호화할 토큰이 비어 있습니다.");
        }

        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer payload = ByteBuffer.allocate(1 + iv.length + ciphertext.length);
            payload.put(FORMAT_VERSION).put(iv).put(ciphertext);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(payload.array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Gmail 토큰 암호화에 실패했습니다.", e);
        }
    }

    public String decrypt(String encodedPayload) {
        try {
            ByteBuffer payload = ByteBuffer.wrap(Base64.getUrlDecoder().decode(encodedPayload));
            if (payload.remaining() <= 1 + IV_LENGTH || payload.get() != FORMAT_VERSION) {
                throw new IllegalArgumentException("지원하지 않는 Gmail 토큰 암호문입니다.");
            }

            byte[] iv = new byte[IV_LENGTH];
            payload.get(iv);
            byte[] ciphertext = new byte[payload.remaining()];
            payload.get(ciphertext);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("Gmail 토큰 복호화에 실패했습니다.", e);
        }
    }

    private SecretKeySpec key() throws GeneralSecurityException {
        properties.validate();
        byte[] keyBytes = MessageDigest.getInstance("SHA-256")
                .digest(properties.getTokenEncryptionKey().getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }
}
