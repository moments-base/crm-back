package com.crm.back.core.mail.google.send.config;

import java.util.UUID;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gmail.read-receipt")
public class GmailReadReceiptProperties {

    private final String baseUrl;

    public GmailReadReceiptProperties(String publicBaseUrl) {
        this.baseUrl = stripTrailingSlash(publicBaseUrl);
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
