package com.crm.back.core.mail.google.send.config;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GmailReadReceiptProperties {

    private final String baseUrl;

    public GmailReadReceiptProperties(
            @Value("${MAIL_PUBLIC_BASE_URL:https://offshore-january-shannon-older.trycloudflare.com}") String baseUrl
    ) {
        this.baseUrl = stripTrailingSlash(baseUrl);
    }

    public String readReceiptUrl(UUID messageId) {
        return baseUrl + "/api/mail/google/messages/read/" + messageId;
    }

    private String stripTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("MAIL_PUBLIC_BASE_URL이 설정되지 않았습니다.");
        }
        String normalized = value.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
